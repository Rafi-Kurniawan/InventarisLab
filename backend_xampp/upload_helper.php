<?php
function process_upload_photo($fileKey, $targetDir = "uploads/") {
    if (!isset($_FILES[$fileKey]) || $_FILES[$fileKey]['error'] !== UPLOAD_ERR_OK) {
        return ["status" => false, "message" => "File foto tidak ditemukan atau terjadi kesalahan saat upload."];
    }

    $fileTmpPath = $_FILES[$fileKey]['tmp_name'];
    $fileName = $_FILES[$fileKey]['name'];
    $fileSize = $_FILES[$fileKey]['size'];
    $fileType = $_FILES[$fileKey]['type'];

    // Cek ukuran max 5MB
    $maxSize = 5 * 1024 * 1024;
    if ($fileSize > $maxSize) {
        return ["status" => false, "message" => "Ukuran file foto maksimal 5MB."];
    }

    // Cek ekstensi
    $fileExtension = strtolower(pathinfo($fileName, PATHINFO_EXTENSION));
    $allowedExtensions = ['jpg', 'jpeg', 'png'];

    if (!in_array($fileExtension, $allowedExtensions)) {
        return ["status" => false, "message" => "Format foto hanya diperbolehkan JPG, JPEG, atau PNG."];
    }

    // Buat folder uploads jika belum ada
    if (!file_exists($targetDir)) {
        mkdir($targetDir, 0777, true);
    }

    // Generator nama file unik
    $newFileName = 'alat_' . time() . '_' . rand(1000, 9999) . '.' . $fileExtension;
    $destPath = $targetDir . $newFileName;

    if (move_uploaded_file($fileTmpPath, $destPath)) {
        return ["status" => true, "filename" => $newFileName];
    } else {
        return ["status" => false, "message" => "Gagal menyimpan file foto ke server."];
    }
}

function delete_old_photo($fileName, $targetDir = "uploads/") {
    if (empty($fileName)) return;
    $filePath = $targetDir . $fileName;
    if (file_exists($filePath) && !str_starts_with($fileName, 'contoh_')) {
        @unlink($filePath);
    }
}
?>
