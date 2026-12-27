-- Simulates 50 distinct clients placing orders concurrently (POST /orders)
-- Usage:
--   LOADTEST_SLUG=<slug> LOADTEST_PRODUCT_ID=<uuid> \
--   wrk -t4 -c50 -d10s --latency -s scripts/loadtest-orders.lua http://127.0.0.1:8080/

-- Teste de escrita para pedido

local slug = os.getenv("LOADTEST_SLUG") or "loadtest-temp"
local product_id = os.getenv("LOADTEST_PRODUCT_ID") or ""
local counter = 0

local body_template = [[{
  "customerName": "Cliente Teste %d",
  "customerPhone": "11999998888",
  "deliveryType": "DELIVERY",
  "address": "Rua de Teste, %d",
  "paymentMethod": "PIX",
  "notes": "Teste de carga",
  "items": [
    { "productId": "%s", "quantity": 2, "notes": "Sem obs" }
  ]
}]]

request = function()
  counter = counter + 1
  local ip_octet = (counter % 50) + 1
  local headers = {
    ["Content-Type"] = "application/json",
    ["CF-Connecting-IP"] = "198.51.100." .. ip_octet
  }
  local body = string.format(body_template, counter, counter, product_id)
  return wrk.format("POST", "/api/public/stores/" .. slug .. "/orders", headers, body)
end
