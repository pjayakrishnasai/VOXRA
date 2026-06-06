// VOXRA Razorpay Payouts API Client
const API_BASE = 'http://localhost:8000/api';

export const createOrder = async (plan, amount, token) => {
  const res = await fetch(`${API_BASE}/payments/create`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({ plan, amount })
  });
  if (!res.ok) throw new Error('Order creation failed.');
  return res.json();
};

export const verifyPayment = async (orderId, paymentId, signature, token) => {
  const res = await fetch(`${API_BASE}/payments/verify`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({ order_id: orderId, payment_id: paymentId, signature })
  });
  if (!res.ok) throw new Error('Checkouts verification failed.');
  return res.json();
};
