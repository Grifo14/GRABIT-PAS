<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Client;
use App\Models\Delivery;
use App\Models\Location;
use App\Models\Login;
use App\Models\Restaurant;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;

class AuthController extends Controller
{
    // POST /api/auth/register - Register a new Client, Restaurant, or Courier
    public function register(Request $request)
    {
        $validated = $request->validate([
            'FLG_User'     => 'required|in:Cl,Emp,Est',
            'Nome'         => 'required|string|max:100',
            'Username'     => 'required|email|max:150|unique:login,Username',
            'PassUser'     => 'required|string|min:3',
            'Firebase_UID' => 'nullable|string|max:128|unique:login,Firebase_UID',

            // Required for Client (Cl) and Restaurant (Emp)
            'Distrito'     => 'required_if:FLG_User,Cl,Emp|nullable|string|max:100',
            'Concelho'     => 'required_if:FLG_User,Cl,Emp|nullable|string|max:100',
            'Rua'          => 'required_if:FLG_User,Cl,Emp|nullable|string|max:150',
            'Cod_Postal'   => 'required_if:FLG_User,Cl,Emp|nullable|string|max:20',

            // Required for Delivery courier (Est)
            'Veiculo'      => 'required_if:FLG_User,Est|nullable|string|max:100',
            'Telefone'     => 'required_if:FLG_User,Est|nullable|string|max:30',
        ]);

        // Create login, address (if needed) and profile atomically
        $login = DB::transaction(function () use ($validated) {
            $newLogin = Login::create([
                'Firebase_UID' => $validated['Firebase_UID'] ?? null,
                'Username'     => $validated['Username'],
                'PassUser'     => Hash::make($validated['PassUser']),
                'FLG_User'     => $validated['FLG_User'],
            ]);

            if ($validated['FLG_User'] === 'Cl') {
                $location = Location::create([
                    'Distrito'   => $validated['Distrito'],
                    'Concelho'   => $validated['Concelho'],
                    'Rua'        => $validated['Rua'],
                    'Cod_Postal' => $validated['Cod_Postal'],
                ]);

                Client::create([
                    'Nome'           => $validated['Nome'],
                    'Saldo'          => 0.00,
                    'Cod_Localidade' => $location->Cod_Localidade,
                    'Cod_Login'      => $newLogin->Cod_Login,
                ]);
            } elseif ($validated['FLG_User'] === 'Emp') {
                $location = Location::create([
                    'Distrito'   => $validated['Distrito'],
                    'Concelho'   => $validated['Concelho'],
                    'Rua'        => $validated['Rua'],
                    'Cod_Postal' => $validated['Cod_Postal'],
                ]);

                Restaurant::create([
                    'Nome'           => $validated['Nome'],
                    'Saldo'          => 0.00,
                    'Rating'         => 4.5,
                    'Ativo'          => 1,
                    'Cod_Localidade' => $location->Cod_Localidade,
                    'Cod_Login'      => $newLogin->Cod_Login,
                ]);
            } elseif ($validated['FLG_User'] === 'Est') {
                Delivery::create([
                    'Nome'      => $validated['Nome'],
                    'Saldo'     => 0.00,
                    'Veiculo'   => $validated['Veiculo'],
                    'Telefone'  => $validated['Telefone'],
                    'Ativo'     => 1,
                    'Cod_Login' => $newLogin->Cod_Login,
                ]);
            }

            return $newLogin;
        });

        return response()->json($this->buildAuthResponse($login), 201);
    }

    // POST /api/auth/login - Login using Firebase_UID or Username + PassUser
    public function login(Request $request)
    {
        $firebaseUid = $request->input('Firebase_UID');
        $username = $request->input('Username');
        $password = $request->input('PassUser');

        // Option 1: Login via Firebase UID (used by Android app in Step 3)
        if ($firebaseUid) {
            $login = Login::where('Firebase_UID', $firebaseUid)->first();

            // If not linked yet, link automatically by matching email
            if (!$login && $username) {
                $login = Login::where('Username', $username)->first();
                if ($login && !$login->Firebase_UID) {
                    $login->Firebase_UID = $firebaseUid;
                    $login->save();
                }
            }

            if (!$login) {
                return response()->json(['message' => 'Conta não encontrada na base de dados.'], 404);
            }

            return response()->json($this->buildAuthResponse($login), 200);
        }

        // Option 2: Classic login via email + password
        $request->validate([
            'Username' => 'required|email',
            'PassUser' => 'required|string',
        ]);

        $login = Login::where('Username', $username)->first();

        if (!$login || !Hash::check($password, $login->PassUser)) {
            return response()->json(['message' => 'Email ou palavra-passe incorretos.'], 401);
        }

        return response()->json($this->buildAuthResponse($login), 200);
    }

    // Helper: builds a consistent JSON response with role and profile data
    private function buildAuthResponse(Login $login): array
    {
        $profile = null;
        $profileId = null;

        if ($login->FLG_User === 'Cl') {
            $profile = $login->client?->load('location');
            $profileId = $profile?->Cod_Cliente;
        } elseif ($login->FLG_User === 'Emp') {
            $profile = $login->restaurant?->load('location');
            $profileId = $profile?->Cod_Empresa;
        } elseif ($login->FLG_User === 'Est') {
            $profile = $login->delivery;
            $profileId = $profile?->Cod_Estafeta;
        }

        return [
            'Cod_Login'    => $login->Cod_Login,
            'FLG_User'     => $login->FLG_User,
            'Username'     => $login->Username,
            'Firebase_UID' => $login->Firebase_UID,
            'profile_id'   => $profileId,
            'profile'      => $profile,
        ];
    }
}
