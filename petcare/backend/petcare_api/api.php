<?php
require 'config.php';

$a  = $_GET['action'] ?? '';
$in = json_decode(file_get_contents('php://input'), true) ?: [];

function need($k) {
    global $in;
    $v = trim((string)($in[$k] ?? ''));
    if ($v === '') out(false, "Data $k wajib diisi");
    return $v;
}

$RES = 'SELECT r.*, s.nama AS layanan FROM reservations r JOIN services s ON s.id = r.service_id ';

switch ($a) {

    // ---------- Autentikasi ----------
    case 'register':
        $nama = need('nama'); $email = need('email'); $phone = need('phone'); $pw = need('password');
        if (!filter_var($email, FILTER_VALIDATE_EMAIL)) out(false, 'Format email tidak valid');
        if (strlen($pw) < 6) out(false, 'Password minimal 6 karakter');
        if (q('SELECT id FROM users WHERE email=? OR phone=?', [$email, $phone])->fetch())
            out(false, 'Email atau nomor HP sudah terdaftar');
        q('INSERT INTO users (nama,email,phone,password) VALUES (?,?,?,?)',
          [$nama, $email, $phone, password_hash($pw, PASSWORD_DEFAULT)]);
        $in = ['identitas' => $email, 'password' => $pw];   // lanjut login otomatis

    case 'login':
        $id = need('identitas'); $pw = need('password');
        $u = q('SELECT * FROM users WHERE email=? OR phone=?', [$id, $id])->fetch();
        if (!$u || !password_verify($pw, $u['password'])) out(false, 'Email/nomor HP atau password salah');
        $t = bin2hex(random_bytes(24));
        q('UPDATE users SET token=? WHERE id=?', [$t, $u['id']]);
        unset($u['password'], $u['token'], $u['created_at']);
        out(true, 'Berhasil', ['token' => $t, 'user' => $u]);

    // ---------- Pelanggan ----------
    case 'services':
        out(true, null, q('SELECT * FROM services ORDER BY id')->fetchAll());

    case 'create_reservation':
        $u = auth();
        $s = q('SELECT * FROM services WHERE id=?', [(int)need('service_id')])->fetch();
        if (!$s) out(false, 'Layanan tidak ditemukan');
        $m = need('tgl_mulai'); $e = need('tgl_selesai');
        $d1 = date_create($m); $d2 = date_create($e);
        if (!$d1 || !$d2 || $d2 < $d1) out(false, 'Tanggal tidak valid');
        $days  = max(1, $d1->diff($d2)->days);
        $total = $s['satuan'] === 'hari' ? $s['harga'] * $days : $s['harga'];
        q('INSERT INTO reservations (user_id,service_id,nama_pemilik,jenis_hewan,nama_hewan,tgl_mulai,tgl_selesai,catatan,total)
           VALUES (?,?,?,?,?,?,?,?,?)',
          [$u['id'], $s['id'], need('nama_pemilik'), need('jenis_hewan'), need('nama_hewan'), $m, $e, $in['catatan'] ?? '', $total]);
        out(true, 'Reservasi berhasil dikirim', ['id' => (int)$pdo->lastInsertId(), 'total' => $total]);

    case 'my_reservations':
        $u = auth();
        out(true, null, q($RES . 'WHERE r.user_id=? ORDER BY r.id DESC', [$u['id']])->fetchAll());

    case 'profile':
        out(true, null, auth());

    case 'update_profile':
        $u = auth();
        q('UPDATE users SET nama=?, phone=? WHERE id=?', [need('nama'), need('phone'), $u['id']]);
        out(true, 'Profil diperbarui', q('SELECT id,nama,email,phone,role FROM users WHERE id=?', [$u['id']])->fetch());

    // ---------- Admin ----------
    case 'stats':
        auth(true);
        out(true, null, [
            'reservasi'  => (int)q('SELECT COUNT(*) FROM reservations')->fetchColumn(),
            'pelanggan'  => (int)q("SELECT COUNT(*) FROM users WHERE role='customer'")->fetchColumn(),
            'layanan'    => (int)q('SELECT COUNT(*) FROM services')->fetchColumn(),
            'pendapatan' => (int)q("SELECT COALESCE(SUM(total),0) FROM reservations WHERE status<>'menunggu'")->fetchColumn(),
        ]);

    case 'all_reservations':
        auth(true);
        out(true, null, q($RES . "ORDER BY FIELD(r.status,'menunggu','diterima','berlangsung','selesai'), r.id DESC")->fetchAll());

    case 'jadwal':
        auth(true);
        out(true, null, q($RES . "WHERE r.status IN ('diterima','berlangsung') ORDER BY r.tgl_mulai")->fetchAll());

    case 'update_status':
        auth(true);
        $st = need('status');
        if (!in_array($st, ['menunggu', 'diterima', 'berlangsung', 'selesai'])) out(false, 'Status tidak valid');
        q('UPDATE reservations SET status=? WHERE id=?', [$st, (int)need('id')]);
        out(true, 'Status diperbarui');

    case 'customers':
        auth(true);
        out(true, null, q("SELECT u.id,u.nama,u.email,u.phone,COUNT(r.id) AS total_reservasi
                           FROM users u LEFT JOIN reservations r ON r.user_id=u.id
                           WHERE u.role='customer' GROUP BY u.id ORDER BY u.nama")->fetchAll());

    case 'service_save':
        auth(true);
        $kat = need('kategori');
        $d = [need('nama'), $kat, $in['deskripsi'] ?? '', (int)need('harga'),
              $kat === 'penitipan' ? 'hari' : 'layanan', $in['fasilitas'] ?? ''];
        if (!empty($in['id'])) {
            q('UPDATE services SET nama=?,kategori=?,deskripsi=?,harga=?,satuan=?,fasilitas=? WHERE id=?', [...$d, (int)$in['id']]);
        } else {
            q('INSERT INTO services (nama,kategori,deskripsi,harga,satuan,fasilitas) VALUES (?,?,?,?,?,?)', $d);
        }
        out(true, 'Layanan disimpan');

    case 'service_delete':
        auth(true);
        try { q('DELETE FROM services WHERE id=?', [(int)need('id')]); }
        catch (PDOException $e) { out(false, 'Layanan masih dipakai pada reservasi'); }
        out(true, 'Layanan dihapus');

    default:
        out(false, 'Aksi tidak dikenal');
}
