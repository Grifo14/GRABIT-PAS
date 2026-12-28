<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Promotion extends Model
{
    // Table name and primary key in MySQL
    protected $table = 'promocao';
    protected $primaryKey = 'Cod_Promocao';

    // Fields that can be mass-assigned
    protected $fillable = [
        'Cod_Empresa',
        'Titulo',
        'Desconto_Percentagem',
        'Ativa',
    ];

    // Link promotion to its restaurant
    public function restaurant()
    {
        return $this->belongsTo(Restaurant::class, 'Cod_Empresa', 'Cod_Empresa');
    }
}