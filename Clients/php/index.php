<?php
session_start();

$apiUrl = "http://localhost:8080/darija-translator/api/translate";
$defaultUser = "IGH";
$defaultPass = "123";

$authError = null;
$translateError = null;
$translatedText = null;
$sourceText = $_POST["text"] ?? "Hello! Where is the nearest train station?";

function sendTranslateRequest(string $url, string $user, string $pass, string $text): array
{
    $payload = json_encode(["text" => $text], JSON_UNESCAPED_UNICODE);

    $ch = curl_init($url);
    curl_setopt_array($ch, [
            CURLOPT_POST => true,
            CURLOPT_POSTFIELDS => $payload,
            CURLOPT_RETURNTRANSFER => true,
            CURLOPT_HTTPAUTH => CURLAUTH_BASIC,
            CURLOPT_USERPWD => $user . ":" . $pass,
            CURLOPT_HTTPHEADER => [
                    "Content-Type: application/json; charset=UTF-8",
                    "Accept: application/json"
            ],
            CURLOPT_TIMEOUT => 30
    ]);

    $rawResponse = curl_exec($ch);
    $httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
    $curlError = curl_error($ch);
    curl_close($ch);

    return [
            "raw" => $rawResponse,
            "code" => $httpCode,
            "curlError" => $curlError
    ];
}

// Déconnexion
if ($_SERVER["REQUEST_METHOD"] === "POST" && ($_POST["action"] ?? "") === "logout") {
    session_unset();
    session_destroy();
    header("Location: " . $_SERVER["PHP_SELF"]);
    exit;
}

// Traitement du formulaire Login (Page 1)
if ($_SERVER["REQUEST_METHOD"] === "POST" && ($_POST["action"] ?? "") === "login") {
    $user = trim($_POST["username"] ?? "");
    $pass = $_POST["password"] ?? "";

    if ($user === "" || $pass === "") {
        $authError = "Please enter your username and password.";
    } else {
        $check = sendTranslateRequest($apiUrl, $user, $pass, "ping");
        if ($check["raw"] === false) {
            $authError = "Erreur de connexion au serveur: " . $check["curlError"];
        } elseif ($check["code"] === 401) {
            $authError = "Username ou Password incorrect (401 Unauthorized).";
        } else {
            $_SESSION["auth_user"] = $user;
            $_SESSION["auth_pass"] = $pass;
            header("Location: " . $_SERVER["PHP_SELF"]);
            exit;
        }
    }
}

$isLoggedIn = isset($_SESSION["auth_user"], $_SESSION["auth_pass"]);

// Traitement du formulaire Traduction (Page 2)
if ($isLoggedIn && $_SERVER["REQUEST_METHOD"] === "POST" && ($_POST["action"] ?? "") === "translate") {
    $trimmed = trim($sourceText);
    if ($trimmed === "") {
        $translateError = "3afak ktb chi texte 9bl ma t-trjmo.";
    } else {
        $res = sendTranslateRequest($apiUrl, $_SESSION["auth_user"], $_SESSION["auth_pass"], $trimmed);
        if ($res["raw"] === false) {
            $translateError = "Erreur cURL: " . $res["curlError"];
        } else {
            $decoded = json_decode($res["raw"], true);
            if ($res["code"] === 401) {
                session_unset();
                session_destroy();
                header("Location: " . $_SERVER["PHP_SELF"]);
                exit;
            } elseif ($res["code"] >= 200 && $res["code"] < 300 && isset($decoded["translatedText"])) {
                $translatedText = $decoded["translatedText"];
            } else {
                $translateError = "Erreur API (HTTP " . $res["code"] . "): " . ($decoded["error"] ?? $res["raw"]);
            }
        }
    }
}
?>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Darija Translator — PHP App</title>
    <style>
        * {
            box-sizing: border-box;
        }
        body {
            margin: 0;
            font-family: "Segoe UI", system-ui, -apple-system, sans-serif;
            background: #f1f5f9;
            color: #0f172a;
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 24px;
        }
        .card {
            width: 100%;
            max-width: 640px;
            background: #ffffff;
            border: 1px solid #e2e8f0;
            border-radius: 14px;
            padding: 28px;
            box-shadow: 0 10px 25px rgba(15, 23, 42, 0.06);
        }
        .header {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 12px;
            margin-bottom: 18px;
        }
        h1 {
            margin: 0;
            font-size: 22px;
            color: #0f172a;
        }
        .subtitle {
            margin: 4px 0 20px;
            font-size: 14px;
            color: #64748b;
        }
        .badge {
            display: inline-block;
            background: #f0fdfa;
            color: #0f766e;
            border: 1px solid #99f6e4;
            padding: 6px 12px;
            border-radius: 999px;
            font-size: 12px;
            font-weight: 600;
            margin-bottom: 16px;
        }
        .field {
            margin-bottom: 14px;
        }
        label {
            display: block;
            font-size: 13px;
            font-weight: 600;
            color: #334155;
            margin-bottom: 6px;
        }
        input[type="text"],
        input[type="password"],
        textarea {
            width: 100%;
            padding: 11px 13px;
            border: 1px solid #cbd5e1;
            border-radius: 9px;
            font-size: 15px;
            font-family: inherit;
            color: #0f172a;
            background: #ffffff;
        }
        input:focus,
        textarea:focus {
            outline: none;
            border-color: #0d9488;
            box-shadow: 0 0 0 3px rgba(13, 148, 136, 0.15);
        }
        textarea {
            min-height: 105px;
            resize: vertical;
        }
        .btn-primary {
            width: 100%;
            padding: 12px 18px;
            border: none;
            border-radius: 9px;
            background: #0d9488;
            color: #ffffff;
            font-size: 15px;
            font-weight: 700;
            cursor: pointer;
        }
        .btn-primary:hover {
            background: #0f766e;
        }
        .btn-secondary {
            padding: 8px 14px;
            border: 1px solid #cbd5e1;
            border-radius: 8px;
            background: #f8fafc;
            color: #0f172a;
            font-size: 13px;
            font-weight: 600;
            cursor: pointer;
        }
        .btn-secondary:hover {
            background: #e2e8f0;
        }
        .result-box {
            margin-top: 20px;
            padding: 16px;
            border-radius: 10px;
            background: #f8fafc;
            border: 1px solid #cbd5e1;
            font-size: 17px;
            line-height: 1.6;
        }
        .result-label {
            font-size: 12px;
            font-weight: 700;
            text-transform: uppercase;
            color: #0d9488;
            margin-bottom: 6px;
        }
        .error-box {
            margin-top: 14px;
            padding: 12px 14px;
            border-radius: 9px;
            background: #fef2f2;
            border: 1px solid #fecaca;
            color: #b91c1c;
            font-size: 14px;
        }
    </style>
</head>
<body>
<div class="card">
    <?php if (!$isLoggedIn): ?>
        <!-- PAGE 1: LOGIN -->
        <h1>Connexion</h1>
        <p class="subtitle">Connectez-vous pour accéder au traducteur Darija.</p>

        <form method="POST">
            <input type="hidden" name="action" value="login" />

            <div class="field">
                <label for="username">Username</label>
                <input
                        type="text"
                        id="username"
                        name="username"
                        value="<?= htmlspecialchars($_POST["username"] ?? $defaultUser, ENT_QUOTES, "UTF-8") ?>"
                        required
                />
            </div>

            <div class="field">
                <label for="password">Password</label>
                <input
                        type="password"
                        id="password"
                        name="password"
                        value="<?= htmlspecialchars($defaultPass, ENT_QUOTES, "UTF-8") ?>"
                        required
                />
            </div>

            <button type="submit" class="btn-primary">Se connecter</button>
        </form>

        <?php if ($authError !== null): ?>
            <div class="error-box"><?= htmlspecialchars($authError, ENT_QUOTES, "UTF-8") ?></div>
        <?php endif; ?>

    <?php else: ?>
        <!-- PAGE 2: TRANSLATOR -->
        <div class="header">
            <h1>Darija Translator</h1>
            <form method="POST" style="margin: 0;">
                <input type="hidden" name="action" value="logout" />
                <button type="submit" class="btn-secondary">Déconnexion</button>
            </form>
        </div>

        <div class="badge">
            Connecté : <?= htmlspecialchars($_SESSION["auth_user"], ENT_QUOTES, "UTF-8") ?>
        </div>

        <form method="POST">
            <input type="hidden" name="action" value="translate" />

            <div class="field">
                <label for="text">Texte à traduire</label>
                <textarea id="text" name="text"><?= htmlspecialchars($sourceText, ENT_QUOTES, "UTF-8") ?></textarea>
            </div>

            <button type="submit" class="btn-primary">Traduire en Darija</button>
        </form>

        <?php if ($translateError !== null): ?>
            <div class="error-box"><?= htmlspecialchars($translateError, ENT_QUOTES, "UTF-8") ?></div>
        <?php elseif ($translatedText !== null): ?>
            <div class="result-box">
                <div class="result-label">Traduction en Darija</div>
                <div><?= htmlspecialchars($translatedText, ENT_QUOTES, "UTF-8") ?></div>
            </div>
        <?php endif; ?>
    <?php endif; ?>
</div>
</body>
</html>
