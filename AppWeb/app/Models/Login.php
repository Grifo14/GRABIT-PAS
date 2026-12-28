<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Login extends Model
{
    // Table name and primary key in MySQL
    protected $table = 'login';
    protected $primaryKey = 'Cod_Login';

    // Fields that can be mass-assigned
    protected $fillable = [
        'Firebase_UID',
        'Username',
        'PassUser',
        'FLG_User',
    ];

    // Hide password hash from JSON responses
    protected $hidden = [
        'PassUser',
    ];

    // A login can belong to one client, restaurant, or delivery courier
    public function client()
    {
        return $this->hasOne(Client::class, 'Cod_Login', 'Cod_Login');
    }

    public function restaurant()
    {
        return $this->hasOne(Restaurant::class, 'Cod_Login', 'Cod_Login');
    }

    public function delivery()
    {
        return $this->hasOne(Delivery::class, 'Cod_Login', 'Cod_Login');
    }
}
