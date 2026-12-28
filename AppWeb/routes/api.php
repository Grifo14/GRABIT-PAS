<?php

use Illuminate\Support\Facades\Route;
use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\Api\RestaurantController;
use App\Http\Controllers\Api\ProductController;
use App\Http\Controllers\Api\ProfileController;
use App\Http\Controllers\Api\OrderController;

// Authentication routes
Route::post('/auth/register', [AuthController::class, 'register']);
Route::post('/auth/login', [AuthController::class, 'login']);

// Restaurant routes
Route::get('/restaurants', [RestaurantController::class, 'index']);
Route::get('/restaurants/{id}', [RestaurantController::class, 'show']);
Route::get('/restaurants/{id}/products', [RestaurantController::class, 'products']);

// Product routes
Route::post('/products', [ProductController::class, 'store']);
Route::put('/products/{id}/stock', [ProductController::class, 'updateStock']);
Route::delete('/products/{id}', [ProductController::class, 'destroy']);

// Profile and Promotion routes
Route::get('/clients/{id}', [ProfileController::class, 'showClient']);
Route::post('/clients/{id}/topup', [ProfileController::class, 'topUpClient']);
Route::get('/deliveries/{id}', [ProfileController::class, 'showDelivery']);
Route::get('/promotions', [ProfileController::class, 'promotions']);

// Order routes
Route::post('/orders', [OrderController::class, 'store']);
Route::get('/clients/{id}/orders', [OrderController::class, 'clientOrders']);
Route::get('/restaurants/{id}/orders', [OrderController::class, 'restaurantOrders']);
Route::get('/deliveries/available-orders', [OrderController::class, 'availableForDelivery']);
Route::get('/deliveries/{id}/current-order', [OrderController::class, 'currentForDelivery']);
Route::put('/orders/{id}/accept-delivery', [OrderController::class, 'acceptDelivery']);
Route::put('/orders/{id}/status', [OrderController::class, 'updateStatus']);