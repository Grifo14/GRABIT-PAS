<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Location extends Model
{
    // Table name and primary key in MySQL
    protected $table = 'localidade';
    protected $primaryKey = 'Cod_Localidade';

    // Fields that can be mass-assigned
    protected $fillable = [
        'Distrito',
        'Concelho',
        'Rua',
        'Cod_Postal',
    ];
}