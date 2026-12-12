<?php
require_once 'koneksi.php';
require_once 'upload_helper.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    echo json_encode(["success" => false, "message" => "Method request harus POST", "data" => null]);
    exit();
}

$id = isset($_POST['id']) ? (int)$_POST['id'] : 0;

if ($id <= 0) {
    echo json_encode(["success" => false, "message" => "ID alat tidak valid", "data" => null]);
    exit();
}

// Ambil foto_alat untuk dihapus nanti
$stmtSelect = $conn->prepare("SELECT foto_alat FROM alat_lab WHERE id = ?");
$stmtSelect->bind_param("i", $id);
$stmtSelect->execute();
$result = $stmtSelect->get_result();

if ($result->num_rows === 0) {
    echo json_encode(["success" => false, "message" => "Data alat tidak ditemukan", "data" => null]);
    exit();
}

$row = $result->fetch_assoc();
$fotoAlat = $row['foto_alat'];
$stmtSelect->close();

// Hapus baris di DB
$stmtDelete = $conn->prepare("DELETE FROM alat_lab WHERE id = ?");
$stmtDelete->bind_param("i", $id);

if ($stmtDelete->execute()) {
    delete_old_photo($fotoAlat);
    echo json_encode(["success" => true, "message" => "Data alat berhasil dihapus", "data" => null]);
} else {
    echo json_encode(["success" => false, "message" => "Gagal menghapus data: " . $stmtDelete->error, "data" => null]);
}

$stmtDelete->close();
$conn->close();
?>
