<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Client;
use App\Models\Delivery;
use App\Models\Order;
use App\Models\OrderItem;
use App\Models\Product;
use App\Models\Restaurant;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class OrderController extends Controller
{
    // POST /api/orders - Create a new order, deduct stock and client balance
    public function store(Request $request)
    {
        $validated = $request->validate([
            'Cod_Cliente'          => 'required|integer|exists:cliente,Cod_Cliente',
            'Cod_Empresa'          => 'required|integer|exists:empresa,Cod_Empresa',
            'items'                => 'required|array|min:1',
            'items.*.Cod_Produto'  => 'required|integer|exists:produto,Cod_Produto',
            'items.*.Quantidade'   => 'required|integer|min:1',
        ]);

        $client = Client::find($validated['Cod_Cliente']);
        $totalPrice = 0;
        $preparedItems = [];

        // Validate stock and calculate real total price from the database
        foreach ($validated['items'] as $item) {
            $product = Product::find($item['Cod_Produto']);

            if ($product->Stock < $item['Quantidade']) {
                return response()->json([
                    'message' => "Stock insuficiente para {$product->Nome}."
                ], 400);
            }

            $totalPrice += $product->Preco_Unitario * $item['Quantidade'];
            $preparedItems[] = [
                'product'  => $product,
                'quantity' => $item['Quantidade'],
            ];
        }

        // Check if client has enough wallet balance
        if ($client->Saldo < $totalPrice) {
            return response()->json([
                'message' => 'Saldo insuficiente na carteira.'
            ], 400);
        }

        // Save order, items, stock and balance atomically
        $order = DB::transaction(function () use ($client, $validated, $totalPrice, $preparedItems) {
            $client->Saldo = $client->Saldo - $totalPrice;
            $client->save();

            $newOrder = Order::create([
                'Cod_Cliente'  => $validated['Cod_Cliente'],
                'Cod_Empresa'  => $validated['Cod_Empresa'],
                'Cod_Estafeta' => null,
                'Valor_Total'  => $totalPrice,
                'Estado'       => 'Pendente',
            ]);

            foreach ($preparedItems as $entry) {
                $product = $entry['product'];
                $qty = $entry['quantity'];

                OrderItem::create([
                    'Cod_Pedido'    => $newOrder->Cod_Pedido,
                    'Cod_Produto'   => $product->Cod_Produto,
                    'Nome_Produto'  => $product->Nome,
                    'Quantidade'    => $qty,
                    'Preco_Na_Hora' => $product->Preco_Unitario,
                ]);

                $product->Stock = $product->Stock - $qty;
                $product->save();
            }

            return $newOrder;
        });

        return response()->json($order->load(['restaurant', 'items']), 201);
    }

    // GET /api/clients/{id}/orders - Order history for one client
    public function clientOrders($clientId)
    {
        $orders = Order::with(['restaurant', 'items'])
            ->where('Cod_Cliente', $clientId)
            ->orderBy('Cod_Pedido', 'desc')
            ->get();

        return response()->json($orders, 200);
    }

    // GET /api/restaurants/{id}/orders?status=Pendente - Orders received by a restaurant
    public function restaurantOrders(Request $request, $restaurantId)
    {
        $query = Order::with(['client.location', 'items'])
            ->where('Cod_Empresa', $restaurantId)
            ->orderBy('Cod_Pedido', 'desc');

        if ($request->query('status')) {
            $query->where('Estado', $request->query('status'));
        }

        return response()->json($query->get(), 200);
    }

    // GET /api/deliveries/available-orders - Orders waiting for a courier
    public function availableForDelivery()
    {
        $orders = Order::with(['restaurant.location', 'client.location', 'items'])
            ->where('Estado', 'A Aguardar Estafeta')
            ->orderBy('Cod_Pedido', 'asc')
            ->get();

        return response()->json($orders, 200);
    }

    // GET /api/deliveries/{id}/current-order - Current active delivery for a courier
    public function currentForDelivery($deliveryId)
    {
        $order = Order::with(['restaurant.location', 'client.location', 'items'])
            ->where('Cod_Estafeta', $deliveryId)
            ->where('Estado', 'Em Caminho')
            ->first();

        return response()->json($order, 200);
    }

    // PUT /api/orders/{id}/accept-delivery - Courier accepts an available order
    public function acceptDelivery(Request $request, $orderId)
    {
        $order = Order::find($orderId);

        if (!$order) {
            return response()->json(['message' => 'Pedido não encontrado.'], 404);
        }

        if ($order->Estado !== 'A Aguardar Estafeta') {
            return response()->json(['message' => 'Este pedido já não está disponível.'], 400);
        }

        $validated = $request->validate([
            'Cod_Estafeta' => 'required|integer|exists:estafeta,Cod_Estafeta',
        ]);

        $order->Cod_Estafeta = $validated['Cod_Estafeta'];
        $order->Estado = 'Em Caminho';
        $order->save();

        return response()->json($order->load(['restaurant.location', 'client.location', 'items']), 200);
    }

    // PUT /api/orders/{id}/status - Update order status and pay restaurant/courier on delivery
    public function updateStatus(Request $request, $orderId)
    {
        $order = Order::find($orderId);

        if (!$order) {
            return response()->json(['message' => 'Pedido não encontrado.'], 404);
        }

        $validated = $request->validate([
            'Estado' => 'required|in:Pendente,A Preparar,A Aguardar Estafeta,Em Caminho,Entregue,Cancelado',
        ]);

        $previousStatus = $order->Estado;
        $newStatus = $validated['Estado'];

        DB::transaction(function () use ($order, $previousStatus, $newStatus) {
            $order->Estado = $newStatus;
            $order->save();

            // Credit restaurant and courier only once when transitioning to Delivered
            if ($newStatus === 'Entregue' && $previousStatus !== 'Entregue') {
                $restaurant = Restaurant::find($order->Cod_Empresa);
                if ($restaurant) {
                    $restaurant->Saldo = $restaurant->Saldo + $order->Valor_Total;
                    $restaurant->save();
                }

                if ($order->Cod_Estafeta) {
                    $delivery = Delivery::find($order->Cod_Estafeta);
                    if ($delivery) {
                        $delivery->Saldo = $delivery->Saldo + 1.90;
                        $delivery->save();
                    }
                }
            }
        });

        return response()->json($order->load(['restaurant', 'items']), 200);
    }
}
