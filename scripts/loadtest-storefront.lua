-- Simulates 50 distinct client IPs browsing the storefront through Nginx
local counter = 0

request = function()
  counter = counter + 1
  local ip_octet = (counter % 50) + 1
  wrk.headers["CF-Connecting-IP"] = "198.51.100." .. ip_octet
  return wrk.format("GET", "/api/public/stores/doceria-demo?page=0&size=20")
end
