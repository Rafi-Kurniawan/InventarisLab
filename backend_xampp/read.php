<?php
require_once 'koneksi.php';

$protocol = isset($_SERVER['HTTPS']) && $_SERVER['HTTPS'] === 'on' ? "https" : "http";
$host = $_SERVER['HTTP_HOST'];
$scriptDir = dirname($_SERVER['SCRIPT_NAME']);
$baseUrl = rtrim($protocol . "://" . $host . $scriptDir, '/') . '/uploads/';

$query = isset($_GET['q']) ? trim($_GET['q']) : '';

if (!empty($query)) {
    $sql = "SELECT * FROM alat_lab WHERE nama_alat LIKE ? ORDER BY id DESC";
    $stmt = $conn->prepare($sql);
    $searchTerm = "%" . $query . "%";
    $stmt->bind_param("s", $searchTerm);
    $stmt->execute();
    $result = $stmt->get_result();
} else {
    $sql = "SELECT * FROM alat_lab ORDER BY id DESC";
    $result = $conn->query($sql);
}

$data = [];
if ($result && $result->num_rows > 0) {
    while ($row = $result->fetch_assoc()) {
        $row['id'] = (int)$row['id'];
        $row['tahun_beli'] = (int)$row['tahun_beli'];
        $row['jumlah_unit'] = (int)$row['jumlah_unit'];
        $row['foto_url'] = $baseUrl . $row['foto_alat'];
        $data[] = $row;
    }
}

echo json_encode([
    "success" => true,
    "message" => "Data berhasil diambil",
    "data" => $data
]);

$conn->close();
?>
