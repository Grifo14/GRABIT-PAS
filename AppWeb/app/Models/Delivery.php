<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Delivery extends Model
{
    // Table name and primary key in MySQL
    protected $table = 'estafeta';
    protected $primaryKey = 'Cod_Estafeta';

    // Fields that can be mass-assigned
    protected $fillable = [
        'Nome',
        'Saldo',
        'Veiculo',
        'Telefone',
        'Ativo',
        'Cod_Login',
    ];

    // Link courier to its login account
    public function login()
    {
        return $this->belongsTo(Login::class, 'Cod_Login', 'Cod_Login');
    }

    // A courier can deliver many orders
    public function orders()
    {
        return $this->hasMany(Order::class, 'Cod_Estafeta', 'Cod_Estafeta');
    }
}