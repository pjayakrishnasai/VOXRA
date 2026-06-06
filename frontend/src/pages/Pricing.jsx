import React from 'react';
import { Link } from 'react-router-dom';

const Pricing = () => {
  const triggerRazorpay = (plan, price) => {
    alert(`💳 Redirecting to Razorpay checkout portal...\nPlan: ${plan.toUpperCase()}\nPrice: INR ${price}`);
  };

  return (
    <div className="min-h-screen bg-[#0A0E17] text-gray-100 py-16 px-6 font-sans">
      <div className="max-w-4xl mx-auto text-center mb-16">
        <Link to="/dashboard" className="text-xs text-blue-500 hover:underline">◀ Return to Studio Dashboard</Link>
        <h1 className="text-4xl font-extrabold text-white tracking-tight mt-4">Simplicity Pricing</h1>
        <p className="text-md text-gray-400 mt-2">Scale localized contents from creators to organizations</p>
      </div>

      <div className="max-w-5xl mx-auto grid grid-cols-1 md:grid-cols-3 gap-8">
        {/* Card 1 */}
        <div className="bg-[#141A29] p-8 rounded-2xl border border-gray-800 flex flex-col justify-between">
          <div>
            <h3 className="text-lg font-bold text-gray-300">Free Tier</h3>
            <div className="text-3xl font-black text-white mt-4 mb-2">₹0 <span className="text-xs text-gray-500">/ forever</span></div>
            <p className="text-xs text-gray-400 mb-6 font-semibold">Perfect for pipeline exploration</p>
            <ul className="text-xs space-y-3 text-gray-400 mb-8">
              <li>✓ 5 translation renders</li>
              <li>✓ Maya & Alex characters</li>
              <li>✓ English and Spanish accents</li>
            </ul>
          </div>
          <button className="w-full py-3 bg-[#0A0E17] border border-gray-800 text-xs text-white font-bold rounded-lg hover:bg-gray-800 transition">Active Limit</button>
        </div>

        {/* Card 2 */}
        <div className="bg-[#141A29] p-8 rounded-2xl border-2 border-blue-500 flex flex-col justify-between relative shadow-xl shadow-blue-500/5">
          <span className="absolute -top-3.5 left-1/2 transform -translate-x-1/2 bg-blue-600 text-white text-[9px] font-black tracking-wider px-3 py-1 rounded-full uppercase">RECOMMENDED</span>
          <div>
            <h3 className="text-lg font-bold text-gray-200">Creator Pro</h3>
            <div className="text-3xl font-black text-white mt-4 mb-2">₹1,999 <span className="text-xs text-gray-500">/ month</span></div>
            <p className="text-xs text-gray-400 mb-6 font-semibold">Ideal for growing publishers</p>
            <ul className="text-xs space-y-3 text-gray-300 mb-8">
              <li>✓ Unlimited video renders</li>
              <li>✓ All 5 characters + Custom import</li>
              <li>✓ 20 Local languages + cloned voiceovers</li>
              <li>✓ High-density lipsync loops on CPU</li>
            </ul>
          </div>
          <button onClick={() => triggerRazorpay('pro', 1999)} className="w-full py-3 bg-blue-600 hover:bg-blue-500 text-xs text-white font-bold rounded-lg transition shadow-md shadow-blue-500/10">Upgrade with Razorpay</button>
        </div>

        {/* Card 3 */}
        <div className="bg-[#141A29] p-8 rounded-2xl border border-gray-800 flex flex-col justify-between">
          <div>
            <h3 className="text-lg font-bold text-gray-300">Business Hub</h3>
            <div className="text-3xl font-black text-white mt-4 mb-2">₹8,999 <span className="text-xs text-gray-500">/ month</span></div>
            <p className="text-xs text-gray-400 mb-6 font-semibold">Ready for production teams</p>
            <ul className="text-xs space-y-3 text-gray-400 mb-8">
              <li>✓ Colaborative workspaces</li>
              <li>✓ 4K output resolution packaging</li>
              <li>✓ Custom AI tone styles integration</li>
              <li>✓ Dedicated VPS worker thread pools</li>
            </ul>
          </div>
          <button onClick={() => triggerRazorpay('business', 8999)} className="w-full py-3 bg-[#0A0E17] border border-gray-800 text-xs text-white font-bold rounded-lg hover:bg-gray-800 transition">Contact Enterprise</button>
        </div>
      </div>
    </div>
  );
};

export default Pricing;
