<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Order;
use App\Models\Product;
use App\Models\Restaurant;

class RestaurantController extends Controller
{
    // GET /api/restaurants - List all active restaurants with their address
    public function index()
    {
        $restaurants = Restaurant::with('location')
            ->where('Ativo', 1)
            ->get();

        return response()->json($restaurants, 200);
    }

    // GET /api/restaurants/{id} - Get one restaurant profile and total earnings
    public function show($id)
    {
        $restaurant = Restaurant::with(['location', 'login'])
            ->find($id);

        if (!$restaurant) {
            return response()->json(['message' => 'Restaurante não encontrado.'], 404);
        }

        // Calculate total earnings from delivered orders
        $totalEarnings = Order::where('Cod_Empresa', $id)
            ->where('Estado', 'Entregue')
            ->sum('Valor_Total');

        return response()->json([
            'restaurant' => $restaurant,
            'earnings' => (float) $totalEarnings,
        ], 200);
    }

    // GET /api/restaurants/{id}/products - List active menu products for a restaurant
    public function products($id)
    {
        $products = Product::where('Cod_Empresa', $id)
            ->where('Ativo', 1)
            ->get();

        return response()->json($products, 200);
    }
}