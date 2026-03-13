# --- CONFIGURATION ---
$JAR_NAME   = "league-vault-backend-0.0.1-SNAPSHOT.jar"
$SERVER_IP  = "78.47.104.222"
$USER       = "root"
$SSH_KEY    = "D:\SSH\league_vault_key"
$DEST_PATH  = "/home/league-vault/"

# --- EXECUTION ---
Write-Host "--- Stopping Service ---"
ssh -i $SSH_KEY "$($USER)@$($SERVER_IP)" "systemctl stop league-vault"

Write-Host "--- Uploading JAR ---"
scp -i $SSH_KEY "target/$JAR_NAME" "$($USER)@$($SERVER_IP):$DEST_PATH"

if ($LASTEXITCODE -eq 0) {
    Write-Host "--- Success: Starting Service ---"
    ssh -i $SSH_KEY "$($USER)@$($SERVER_IP)" "systemctl start league-vault"
    Write-Host "--- Deployment Finished ---"
} else {
    Write-Host "--- Error: Upload failed ---"
}