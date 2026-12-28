<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class OrderItem extends Model
{
    // Table name and primary key in MySQL
    protected $table = 'pedido_detalhe';
    protected $primaryKey = 'Cod_Detalhe';

    // Fields that can be mass-assigned
    protected $fillable = [
        'Cod_Pedido',
        'Cod_Produto',
        'Nome_Produto',
        'Quantidade',
        'Preco_Na_Hora',
    ];

    // Link item to its parent order
    public function order()
    {
        return $this->belongsTo(Order::class, 'Cod_Pedido', 'Cod_Pedido');
    }

    // Link item to its product
    public function product()
    {
        return $this->belongsTo(Product::class, 'Cod_Produto', 'Cod_Produto');
    }
}