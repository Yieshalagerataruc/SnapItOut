<?php
header('Content-Type: application/json');

$servername = "localhost";
$username = "root"; // default xampp user
$password = ""; // default xampp password
$dbname = "snapitout_db";

// Create connection
$conn = new mysqli($servername, $username, $password, $dbname);

if ($conn->connect_error) {
  die("Connection failed: " . $conn->connect_error);
}

$query = isset($_POST['query']) ? $_POST['query'] : "";

if ($query != "") {
    $stmt = $conn->prepare("SELECT name, image FROM templates WHERE name LIKE ?");
    $searchQuery = "%" . $query . "%";
    $stmt->bind_param("s", $searchQuery);
} else {
    $stmt = $conn->prepare("SELECT name, image FROM templates ORDER BY created_at DESC LIMIT 20");
}

$stmt->execute();
$result = $stmt->get_result();

$templates = array();
while($row = $result->fetch_assoc()) {
    $templates[] = $row;
}

echo json_encode($templates);

$stmt->close();
$conn->close();
?>
