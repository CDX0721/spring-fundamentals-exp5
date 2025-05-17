
Post测试
```http request
POST http://localhost:8080/shops/4/draftproducts
Content-Type: application/json
Accept-Language: en

{
"name": "好好学习",
"originalPrice": -1,
"originPlace": "厦门",
"unit": "台"
}
```
get测试
```http request
GET http://localhost:8080/shops/2/draftproducts/1
```
