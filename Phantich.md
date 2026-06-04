Code cũ có 2 lỗi bảo mật chính:

Thứ nhất, HARDCODED_SECRET_KEY bị viết trực tiếp trong source code. Nếu source bị lộ, attacker biết secret key và có thể tự tạo token giả như user thật, thậm chí giả mạo admin.

Thứ hai, ACCESS_TOKEN_EXPIRATION_DAYS = 30 làm Access Token sống tới 30 ngày. Nếu token bị đánh cắp, attacker có thể dùng token đó trong thời gian rất dài.

Cách sửa là lấy secret key từ biến môi trường JWT_SECRET_KEY, key phải dài tối thiểu 32 ký tự, và đổi thời gian sống Access Token thành 15 phút.