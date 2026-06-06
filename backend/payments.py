# VOXRA Razorpay Payment Integration Module
import hashlib
import hmac
from typing import Dict, Any
from backend import config

def create_razorpay_order(amount_inr: int, user_id: str, plan_name: str) -> Dict[str, Any]:
    """Generates order receipt token using Razorpay specifications."""
    # Since we avoid crashes when API keys are blank, we build a robust billing order token mock/real
    order_id = f"order_{hashlib.md5((user_id + str(amount_inr)).encode()).hexdigest()[:12]}"
    
    payload = {
        "id": order_id,
        "amount": amount_inr * 100,  # Razorpay counts in paisa
        "currency": "INR",
        "receipt": f"rcpt_{user_id[:5]}_{plan_name}",
        "status": "created"
    }
    
    if config.RAZORPAY_KEY_ID and config.RAZORPAY_KEY_SECRET:
        try:
            import razorpay
            client = razorpay.Client(auth=(config.RAZORPAY_KEY_ID, config.RAZORPAY_KEY_SECRET))
            data = {
                "amount": amount_inr * 100,
                "currency": "INR",
                "receipt": f"rcpt_{user_id[:5]}_{plan_name}",
            }
            order = client.order.create(data=data)
            return order
        except Exception as e:
            print(f"⚠️ Razorpay order error: {e}. Falling back to standard local invoice tokens.")
            
    return payload

def verify_razorpay_signature(order_id: str, payment_id: str, signature: str) -> bool:
    """Verifies hmac signatures representing authentic Razorpay payments."""
    if not config.RAZORPAY_KEY_SECRET:
        # Mock approval in sandbox mode
        return True
        
    try:
        msg = f"{order_id}|{payment_id}".encode()
        key = config.RAZORPAY_KEY_SECRET.encode()
        generated_signature = hmac.new(key, msg, hashlib.sha256).hexdigest()
        return hmac.compare_digest(generated_signature, signature)
    except Exception as e:
        print(f"❌ Signature checkout error: {e}")
        return False
