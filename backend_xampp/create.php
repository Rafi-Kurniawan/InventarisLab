<?php
require_once 'koneksi.php';
require_once 'upload_helper.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    echo json_encode(["success" => false, "message" => "Method request harus POST", "data" => null]);
    exit();
}

$nama_alat   = isset($_POST['nama_alat']) ? trim($_POST['nama_alat']) : '';
$tahun_beli  = isset($_POST['tahun_beli']) ? (int)$_POST['tahun_beli'] : 0;
$jumlah_unit = isset($_POST['jumlah_unit']) ? (int)$_POST['jumlah_unit'] : -1;

$currentYear = (int)date("Y");
if (strlen($nama_alat) < 3 || strlen($nama_alat) > 100) {
    echo json_encode(["success" => false, "message" => "Nama alat wajib diisi (3-100 karakter)", "data" => null]);
    exit();
}
if ($tahun_beli < 1990 || $tahun_beli > $currentYear) {
    echo json_encode(["success" => false, "message" => "Tahun beli harus antara 1990 dan $currentYear", "data" => null]);
    exit();
}
if ($jumlah_unit < 0 || $jumlah_unit > 9999) {
    echo json_encode(["success" => false, "message" => "Jumlah unit harus berupa angka 0 atau lebih", "data" => null]);
    exit();
}

$uploadResult = process_upload_photo('foto_alat');
if (!$uploadResult['status']) {
    echo json_encode(["success" => false, "message" => $uploadResult['message'], "data" => null]);
    exit();
}

$foto_alat = $uploadResult['filename'];

$stmt = $conn->prepare("INSERT INTO alat_lab (nama_alat, tahun_beli, jumlah_unit, foto_alat) VALUES (?, ?, ?, ?)");
$stmt->bind_param("siis", $nama_alat, $tahun_beli, $jumlah_unit, $foto_alat);

if ($stmt->execute()) {
    echo json_encode([
        "success" => true,
        "message" => "Data alat berhasil disimpan",
        "data" => [
            "id" => $stmt->insert_id,
            "nama_alat" => $nama_alat,
            "tahun_beli" => $tahun_beli,
            "jumlah_unit" => $jumlah_unit,
            "foto_alat" => $foto_alat
        ]
    ]);
} else {
    echo json_encode(["success" => false, "message" => "Gagal menyimpan ke database: " . $stmt->error, "data" => null]);
}

$stmt->close();
$conn->close();
?>
