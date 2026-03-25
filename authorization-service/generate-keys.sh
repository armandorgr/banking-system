#!/usr/bin/env bash
# =============================================================================
# generate-keys.sh
# Generates RSA-2048 private and public keys in PKCS8/X509 PEM format.
# Run this script once before starting the service for the first time.
#
# Usage:
#   chmod +x generate-keys.sh
#   ./generate-keys.sh
# =============================================================================

set -e

KEYS_DIR="authorization-container/src/main/resources/keys"
mkdir -p "$KEYS_DIR"

echo "Generating RSA-2048 private key..."
openssl genrsa -out "$KEYS_DIR/private_raw.pem" 2048

echo "Converting to PKCS8 format (required by JwtService)..."
openssl pkcs8 -topk8 -inform PEM -outform PEM -nocrypt \
  -in "$KEYS_DIR/private_raw.pem" \
  -out "$KEYS_DIR/private.pem"

echo "Extracting public key..."
openssl rsa -in "$KEYS_DIR/private_raw.pem" -pubout \
  -out "$KEYS_DIR/public.pem"

# Remove the intermediate raw key
rm "$KEYS_DIR/private_raw.pem"

echo ""
echo "Keys generated successfully:"
echo "  Private key : $KEYS_DIR/private.pem"
echo "  Public key  : $KEYS_DIR/public.pem"
echo ""
echo "IMPORTANT: Add keys/ to .gitignore — never commit private keys!"
