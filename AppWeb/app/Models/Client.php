<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Client extends Model
{
    // Table name and primary key in MySQL
    protected $table = 'cliente';
    protected $primaryKey = 'Cod_Cliente';

    // Fields that can be mass-assigned
    protected $fillable = [
        'Nome',
        'Saldo',
        'Cod_Localidade',
        'Cod_Login',
    ];

    // Link client to its address
    public function location()
    {
        return $this->belongsTo(Location::class, 'Cod_Localidade', 'Cod_Localidade');
    }

    // Link client to its login account
    public function login()
    {
        return $this->belongsTo(Login::class, 'Cod_Login', 'Cod_Login');
    }

    // A client can have many orders
    public function orders()
    {
        return $this->hasMany(Order::class, 'Cod_Cliente', 'Cod_Cliente');
    }
}