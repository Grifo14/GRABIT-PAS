<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Restaurant extends Model
{
    // Table name and primary key in MySQL
    protected $table = 'empresa';
    protected $primaryKey = 'Cod_Empresa';

    // Fields that can be mass-assigned
    protected $fillable = [
        'Nome',
        'Saldo',
        'Rating',
        'Ativo',
        'Cod_Localidade',
        'Cod_Login',
    ];

    // Link restaurant to its address
    public function location()
    {
        return $this->belongsTo(Location::class, 'Cod_Localidade', 'Cod_Localidade');
    }

    // Link restaurant to its login account
    public function login()
    {
        return $this->belongsTo(Login::class, 'Cod_Login', 'Cod_Login');
    }

    // A restaurant has many menu products
    public function products()
    {
        return $this->hasMany(Product::class, 'Cod_Empresa', 'Cod_Empresa');
    }

    // A restaurant receives many orders
    public function orders()
    {
        return $this->hasMany(Order::class, 'Cod_Empresa', 'Cod_Empresa');
    }

    // A restaurant can have many promotions
    public function promotions()
    {
        return $this->hasMany(Promotion::class, 'Cod_Empresa', 'Cod_Empresa');
    }
}