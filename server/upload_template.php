<?php
header('Content-Type: text/plain');

$servername = "localhost";
$username = "root"; // default xampp user
$password = ""; // default xampp password
$dbname = "snapitout_db";

// Create connection
$conn = new mysqli($servername, $username, $password, $dbname);

// Check connection
if ($conn->connect_error) {
  die("Connection failed: " . $conn->connect_error);
}

$name = $_POST['name'];
$image = $_POST['image'];

if(empty($name) || empty($image)){
    echo "error: missing parameters";
    exit;
}

$stmt = $conn->prepare("INSERT INTO templates (name, image) VALUES (?, ?)");
$stmt->bind_param("ss", $name, $image);

if ($stmt->execute()) {
  echo "success";
} else {
  echo "error: " . $stmt->error;
}

$stmt->close();
$conn->close();
?>
