<?php
// ====== Ubah sesuai server Anda ======
$DB_HOST = 'localhost';
$DB_NAME = 'petcare';
$DB_USER = 'root';
$DB_PASS = '';
// =====================================

header('Content-Type: application/json; charset=utf-8');
header('Access-Control-Allow-Origin: *');

function out($ok, $msg = null, $data = null) {
    echo json_encode(['success' => $ok, 'message' => $msg, 'data' => $data]);
    exit;
}

try {
    $pdo = new PDO("mysql:host=$DB_HOST;dbname=$DB_NAME;charset=utf8mb4", $DB_USER, $DB_PASS, [
        PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
    ]);
} catch (Exception $e) {
    out(false, 'Koneksi database gagal');
}

function q($sql, $p = []) {
    global $pdo;
    $s = $pdo->prepare($sql);
    $s->execute($p);
    return $s;
}

// Token dikirim aplikasi lewat header X-Token
function auth($adminOnly = false) {
    $t = $_SERVER['HTTP_X_TOKEN'] ?? '';
    $u = $t === '' ? null : q('SELECT * FROM users WHERE token=?', [$t])->fetch();
    if (!$u) out(false, 'Sesi berakhir, silakan login ulang');
    if ($adminOnly && $u['role'] !== 'admin') out(false, 'Akses ditolak');
    unset($u['password'], $u['token'], $u['created_at']);
    return $u;
}
