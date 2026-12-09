import sys, json, base64, hashlib
from pathlib import Path
from cryptography.hazmat.primitives.serialization import load_der_public_key
from cryptography.hazmat.primitives.asymmetric import ec
from cryptography.hazmat.primitives import hashes
payload = Path(sys.argv[1]).read_bytes()
proof = json.loads(Path(sys.argv[2]).read_text())
if proof['format'] != 'UTIC-DIS-detached-v1' or proof['algorithm'] != 'SHA256withECDSA': raise ValueError('Unexpected format')
if hashlib.sha256(payload).hexdigest() != proof['register_sha256']: raise ValueError('Register hash mismatch')
key = load_der_public_key(base64.b64decode(proof['public_key_spki_base64'],validate=True))
if not isinstance(key,ec.EllipticCurvePublicKey) or not isinstance(key.curve,ec.SECP256R1): raise ValueError('Unexpected key')
key.verify(base64.b64decode(proof['signature_der_base64'],validate=True), payload, ec.ECDSA(hashes.SHA256()))
print('Signature valid for supplied public key and exact register bytes; identity and time not independently verified.')
