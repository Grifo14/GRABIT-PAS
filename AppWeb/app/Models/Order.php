<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Order extends Model
{
    // Table name and primary key in MySQL
    protected $table = 'pedido';
    protected $primaryKey = 'Cod_Pedido';

    // Fields that can be mass-assigned
    protected $fillable = [
        'Data_Hora',
        'Valor_Total',
        'Estado',
        'Cod_Cliente',
        'Cod_Empresa',
        'Cod_Estafeta',
    ];

    // Link order to its client
    public function client()
    {
        return $this->belongsTo(Client::class, 'Cod_Cliente', 'Cod_Cliente');
    }

    // Link order to its restaurant
    public function restaurant()
    {
        return $this->belongsTo(Restaurant::class, 'Cod_Empresa', 'Cod_Empresa');
    }

    // Link order to its assigned courier (can be null)
    public function delivery()
    {
        return $this->belongsTo(Delivery::class, 'Cod_Estafeta', 'Cod_Estafeta');
    }

    // An order has many order items
    public function items()
    {
        return $this->hasMany(OrderItem::class, 'Cod_Pedido', 'Cod_Pedido');
    }
}