<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Client;
use App\Models\Delivery;
use App\Models\Order;
use App\Models\Promotion;
use Illuminate\Http\Request;

class ProfileController extends Controller
{
    // GET /api/clients/{id} - Get client profile with address and login info
    public function showClient($id)
    {
        $client = Client::with(['location', 'login'])->find($id);

        if (!$client) {
            return response()->json(['message' => 'Cliente não encontrado.'], 404);
        }

        return response()->json($client, 200);
    }

    // POST /api/clients/{id}/topup - Add money to client virtual wallet
    public function topUpClient(Request $request, $id)
    {
        $client = Client::find($id);

        if (!$client) {
            return response()->json(['message' => 'Cliente não encontrado.'], 404);
        }

        $validated = $request->validate([
            'amount' => 'required|numeric|min:0.01',
        ]);

        $client->Saldo = $client->Saldo + $validated['amount'];
        $client->save();

        return response()->json($client, 200);
    }

    // GET /api/deliveries/{id} - Get courier profile and total delivery earnings
    public function showDelivery($id)
    {
        $delivery = Delivery::with('login')->find($id);

        if (!$delivery) {
            return response()->json(['message' => 'Estafeta não encontrado.'], 404);
        }

        // Count completed deliveries and compute earnings (1.90 EUR per delivery)
        $deliveredCount = Order::where('Cod_Estafeta', $id)
            ->where('Estado', 'Entregue')
            ->count();

        $totalEarnings = $deliveredCount * 1.90;

        return response()->json([
            'delivery'        => $delivery,
            'delivered_count' => $deliveredCount,
            'earnings'        => (float) $totalEarnings,
        ], 200);
    }

    // GET /api/promotions - List all active promotions with their restaurant
    public function promotions()
    {
        $promotions = Promotion::with('restaurant')
            ->where('Ativa', 1)
            ->get();

        return response()->json($promotions, 200);
    }
}