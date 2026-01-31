# 🔌 API 계약

## POST /api/chat

### Response
{
"message": "응답 텍스트",
"actions": [
{
"type": "redirect",
"label": "주문 취소",
"payload": {
"url": "/orders/123/cancel"
}
}
]
}
