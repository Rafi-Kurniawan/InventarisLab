<?php
require_once 'koneksi.php';
require_once 'upload_helper.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    echo json_encode(["success" => false, "message" => "Method request harus POST", "data" => null]);
    exit();
}

$id          = isset($_POST['id']) ? (int)$_POST['id'] : 0;
$nama_alat   = isset($_POST['nama_alat']) ? trim($_POST['nama_alat']) : '';
$tahun_beli  = isset($_POST['tahun_beli']) ? (int)$_POST['tahun_beli'] : 0;
$jumlah_unit = isset($_POST['jumlah_unit']) ? (int)$_POST['jumlah_unit'] : -1;

if ($id <= 0) {
    echo json_encode(["success" => false, "message" => "ID alat tidak valid", "data" => null]);
    exit();
}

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

// Cek data lama di database
$checkStmt = $conn->prepare("SELECT foto_alat FROM alat_lab WHERE id = ?");
$checkStmt->bind_param("i", $id);
$checkStmt->execute();
$checkResult = $checkStmt->get_result();

if ($checkResult->num_rows === 0) {
    echo json_encode(["success" => false, "message" => "Data alat tidak ditemukan", "data" => null]);
    exit();
}

$rowLama = $checkResult->fetch_assoc();
$fotoLama = $rowLama['foto_alat'];
$checkStmt->close();

$hasNewPhoto = isset($_FILES['foto_alat']) && $_FILES['foto_alat']['error'] === UPLOAD_ERR_OK;

if ($hasNewPhoto) {
    $uploadResult = process_upload_photo('foto_alat');
    if (!$uploadResult['status']) {
        echo json_encode(["success" => false, "message" => $uploadResult['message'], "data" => null]);
        exit();
    }
    $fotoBaru = $uploadResult['filename'];

    $stmt = $conn->prepare("UPDATE alat_lab SET nama_alat = ?, tahun_beli = ?, jumlah_unit = ?, foto_alat = ? WHERE id = ?");
    $stmt->bind_param("siisi", $nama_alat, $tahun_beli, $jumlah_unit, $fotoBaru, $id);

    if ($stmt->execute()) {
        delete_old_photo($fotoLama);
        echo json_encode(["success" => true, "message" => "Data alat berhasil diperbarui", "data" => null]);
    } else {
        echo json_encode(["success" => false, "message" => "Gagal memperbarui data: " . $stmt->error, "data" => null]);
    }
    $stmt->close();
} else {
    $stmt = $conn->prepare("UPDATE alat_lab SET nama_alat = ?, tahun_beli = ?, jumlah_unit = ? WHERE id = ?");
    $stmt->bind_param("siii", $nama_alat, $tahun_beli, $jumlah_unit, $id);

    if ($stmt->execute()) {
        echo json_encode(["success" => true, "message" => "Data alat berhasil diperbarui", "data" => null]);
    } else {
        echo json_encode(["success" => false, "message" => "Gagal memperbarui data: " . $stmt->error, "data" => null]);
    }
    $stmt->close();
}

$conn->close();
?>
