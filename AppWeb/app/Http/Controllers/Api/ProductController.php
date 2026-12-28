<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Product;
use Illuminate\Http\Request;

class ProductController extends Controller
{
    // POST /api/products - Create a new menu product for a restaurant
    public function store(Request $request)
    {
        $validated = $request->validate([
            'Cod_Empresa'    => 'required|integer|exists:empresa,Cod_Empresa',
            'Nome'           => 'required|string|max:100',
            'Descricao'      => 'nullable|string',
            'Preco_Unitario' => 'required|numeric|min:0',
            'Stock'          => 'nullable|integer|min:0',
        ]);

        $product = Product::create([
            'Cod_Empresa'    => $validated['Cod_Empresa'],
            'Nome'           => $validated['Nome'],
            'Descricao'      => $validated['Descricao'] ?? '',
            'Preco_Unitario' => $validated['Preco_Unitario'],
            'Stock'          => $validated['Stock'] ?? 0,
            'Ativo'          => 1,
        ]);

        return response()->json($product, 201);
    }

    // PUT /api/products/{id}/stock - Update stock quantity of a product
    public function updateStock(Request $request, $id)
    {
        $product = Product::find($id);

        if (!$product) {
            return response()->json(['message' => 'Produto não encontrado.'], 404);
        }

        $validated = $request->validate([
            'Stock' => 'required|integer|min:0',
        ]);

        $product->Stock = $validated['Stock'];
        $product->save();

        return response()->json($product, 200);
    }

    // DELETE /api/products/{id} - Remove a product from the menu
    public function destroy($id)
    {
        $product = Product::find($id);

        if (!$product) {
            return response()->json(['message' => 'Produto não encontrado.'], 404);
        }

        $product->delete();

        return response()->json(['message' => 'Produto removido com sucesso.'], 200);
    }
}