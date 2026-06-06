/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        darkBg: "#FDF8F6",
        surfaceBg: "#FFFFFF",
        activeBlue: "#6750A4",
        successGreen: "#4CAF50"
      }
    },
  },
  plugins: [],
}
