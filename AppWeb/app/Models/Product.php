<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Product extends Model
{
    // Table name and primary key in MySQL
    protected $table = 'produto';
    protected $primaryKey = 'Cod_Produto';

    // Fields that can be mass-assigned
    protected $fillable = [
        'Nome',
        'Descricao',
        'Stock',
        'Preco_Unitario',
        'Ativo',
        'Cod_Empresa',
    ];

    // Link product to its restaurant
    public function restaurant()
    {
        return $this->belongsTo(Restaurant::class, 'Cod_Empresa', 'Cod_Empresa');
    }
}