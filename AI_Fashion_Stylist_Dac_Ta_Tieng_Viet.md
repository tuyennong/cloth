# AI Fashion Stylist

## Tài liệu đặc tả sản phẩm và kỹ thuật

**Phiên bản tài liệu:** 1.1\
**Loại dự án:** Ứng dụng Android native\
**Tên sản phẩm:** AI Fashion Stylist\
**Định hướng giao diện:** Cute Pastel -- dễ thương nhưng cao cấp\
**Ngôn ngữ:** Tiếng Anh và Tiếng Việt\
**Trải nghiệm cốt lõi:** Gợi ý trang phục bằng AI và thử đồ ảo 3D

------------------------------------------------------------------------

## 1. Tổng quan sản phẩm

AI Fashion Stylist là trợ lý thời trang cá nhân ứng dụng trí tuệ nhân
tạo. Ứng dụng gợi ý trang phục dựa trên tủ đồ của người dùng, thời tiết,
hoàn cảnh sử dụng, sở thích phong cách và thông tin vóc dáng do người
dùng tự nguyện cung cấp.

Người dùng có thể lưu các bộ trang phục yêu thích và xem trước trang
phục dưới dạng hình 3D do AI tạo thông qua tính năng Thử đồ ảo 3D.

Sản phẩm hướng đến trải nghiệm trực quan, dễ sử dụng và phù hợp với
nhiều nhóm tuổi. Hệ thống nên ưu tiên phối đồ từ những món người dùng
đang sở hữu, đồng thời có thể đề xuất sản phẩm từ danh mục thời trang
trực tuyến.

Người dùng được vào app ngay và có thể khám phá mọi màn hình trước khi
chia sẻ thông tin cá nhân. Thông tin còn thiếu chỉ được hỏi sau, khi một
chức năng cụ thể cần đến, và luôn dùng giọng điệu thân thiện, hướng tới
việc hoàn thành.

### Nguyên tắc phát triển sản phẩm

-   **Ưu tiên hình ảnh:** Hình ảnh quần áo và outfit phải nổi bật; hạn
    chế các đoạn văn bản dài.
-   **Thao tác nhanh:** Các chức năng thường dùng nên thực hiện được với
    ít bước nhất có thể.
-   **Vào app trước, hỏi sau:** Cho người dùng vào ứng dụng ngay và chỉ
    yêu cầu thông tin khi thật sự cần cho một chức năng.
-   **Song ngữ mặc định:** Tiếng Anh và Tiếng Việt đều là ngôn ngữ chính
    thức trên mọi màn hình.
-   **Dễ thương nhưng cao cấp:** Giao diện thân thiện, hiện đại, sử dụng
    màu pastel nhưng không mang cảm giác trẻ con.
-   **Cá nhân hóa:** Gợi ý dựa trên nhóm tuổi, sở thích, tủ đồ, thời
    tiết và hoàn cảnh sử dụng.
-   **Ưu tiên quyền riêng tư:** Ảnh cá nhân và thông tin vóc dáng là tùy
    chọn, cần được bảo vệ.
-   **Minh bạch về AI:** Kết quả thử đồ ảo chỉ là hình ảnh mô phỏng,
    không đảm bảo kích cỡ, độ vừa vặn hay diện mạo chính xác ngoài đời
    thực.

------------------------------------------------------------------------

## 2. Nhóm người dùng mục tiêu

Ứng dụng sử dụng một hệ thống thiết kế thống nhất, đồng thời điều chỉnh
nội dung và cách tương tác phù hợp với 7 nhóm tuổi:

  ------------------------------------------------------------------------
  Nhóm                                       Độ tuổi Định hướng trải
                                                     nghiệm
  --------------------- ---------------------------- ---------------------
  Trẻ nhỏ                                       0--5 Cha mẹ hoặc người
                                                     giám hộ quản lý hồ sơ
                                                     và lựa chọn

  Tiểu học                                     6--10 Hình ảnh đơn giản,
                                                     cần sự tham gia của
                                                     phụ huynh

  Trung học cơ sở                             11--14 Phong cách phù hợp
                                                     lứa tuổi, thoải mái

  Trung học phổ thông                         15--17 Cập nhật xu hướng
                                                     nhưng vẫn phù hợp độ
                                                     tuổi

  Người trẻ                                   18--30 Đi làm, đi học, hẹn
                                                     hò, tiệc, du lịch,
                                                     thường ngày

  Trung niên                                  31--59 Trang phục thực tế,
                                                     linh hoạt, phù hợp
                                                     hoàn cảnh

  Cao tuổi                                       60+ Chữ dễ đọc, thao tác
                                                     rõ ràng, ưu tiên sự
                                                     thoải mái
  ------------------------------------------------------------------------

Đối với người chưa thành niên, ứng dụng cần có cơ chế đồng ý phù hợp từ
cha mẹ/người giám hộ và bảo vệ quyền riêng tư theo độ tuổi. Không công
khai ảnh hoặc hồ sơ của trẻ em.

Nhóm tuổi là tùy chọn ở lần mở đầu. Nếu chưa có, ứng dụng dùng phong
cách và giọng điệu trung tính, phù hợp người trưởng thành, cho đến khi
người dùng cung cấp trong đúng ngữ cảnh.

------------------------------------------------------------------------

## 3. Hành trình sử dụng chính

Ứng dụng theo hướng **vào app trước**: người dùng mới được đưa thẳng vào
ứng dụng và có thể khám phá trước khi cung cấp bất kỳ thông tin cá nhân
nào. Việc khai báo được thực hiện **dần dần**, chỉ khi một chức năng thực
sự cần đến.

1.  Mở ứng dụng và vào thẳng Trang chủ ở Guest Mode với hồ sơ mẫu và sở
    thích mặc định.
2.  Xem tủ đồ, danh mục sản phẩm và các gợi ý outfit.
3.  Thêm quần áo vào tủ đồ số bằng camera, thư viện ảnh hoặc danh mục ảo.
4.  Chọn hoàn cảnh sử dụng hoặc để ứng dụng đề xuất.
5.  Tạo từ 5--10 gợi ý phối đồ.
6.  Xem lý do AI đề xuất từng bộ trang phục.
7.  Lưu outfit hoặc thay một món đồ.
8.  Bấm **Tạo bản 3D** để tạo hình thử đồ 3D. Nếu thiếu thông tin cần
    thiết, ứng dụng hiển thị một bước khai báo ngắn, thân thiện và chỉ hỏi
    đúng thông tin đó.
9.  Xem kết quả 3D; lưu hoặc xóa.
10. Chỉ chia sẻ kết quả sau khi kiểm tra cài đặt quyền riêng tư.

### 3.1. Nguyên tắc khai báo dần

-   Không có màn hình onboarding bắt buộc. Nhóm tuổi, phong cách, màu sắc,
    thông tin vóc dáng, ảnh cá nhân và vị trí đều là tùy chọn ở lần mở
    đầu.
-   Chỉ hỏi một thông tin khi người dùng bắt đầu thao tác cần đến nó.
-   Lần tạo bản 3D đầu tiên là luồng duy nhất có thể yêu cầu bổ sung
    thông tin còn thiếu trước khi tiếp tục. Ở các chức năng khác, lời nhắc
    chỉ là gợi ý tùy chọn và người dùng vẫn tiếp tục được với giá trị mặc
    định.
-   Hỏi từng thông tin một, giải thích ngắn gọn lợi ích và cho biết còn
    bao nhiêu bước.
-   Cho phép **Để sau** với thông tin không bắt buộc, và nhắc hoàn thiện
    trong mục Cá nhân.
-   Không chặn việc xem tủ đồ hay tạo outfit chỉ vì hồ sơ chưa đầy đủ;
    dùng giá trị mặc định hợp lý thay thế.

### 3.2. Giọng điệu thông báo

Các lời nhắc thiếu thông tin phải tạo cảm giác đang tiến gần đích, không
phải lệnh yêu cầu.

-   Nên dùng: "Chỉ còn 1 bước nữa thôi!", "Sắp xong rồi --- thêm ảnh để
    xem bản 3D nhé.", "Đã xong 1/2 bước".
-   Tránh dùng: "Bắt buộc", "Bạn phải", "Không hợp lệ", "Hoàn thiện hồ sơ
    để tiếp tục".
-   Ví dụ tiếng Anh: "Just one more step!", "Almost there --- add a photo
    to see your 3D look.", "1 of 2 done".
-   Luôn đi kèm thông tin còn thiếu với lợi ích mà nó mang lại và một lựa
    chọn nhẹ nhàng như **Để sau**.

------------------------------------------------------------------------

## 4. Hệ thống thiết kế giao diện

### 4.1. Định hướng hình ảnh

**Cute Pastel -- dễ thương nhưng cao cấp**

Giao diện cần tạo cảm giác ấm áp, hiện đại, sạch sẽ và thân thiện. Ưu
tiên hình ảnh trang phục lớn, thẻ bo tròn, đổ bóng nhẹ và các chi tiết
trang trí vừa phải.

### 4.2. Bảng màu

  Tên màu     Mã HEX      Mục đích
  ----------- ----------- -----------------------------
  Cream       `#FFF7F2`   Nền chính
  Soft Pink   `#FFDDE5`   Màu nhấn chính
  Lavender    `#E8DFFF`   Màu nhấn phụ
  Mint        `#DFF2E7`   Nền phụ/trạng thái tích cực
  Peach       `#FFE9C9`   Màu nhấn ấm
  Dark Text   `#393542`   Màu chữ chính

### 4.3. Font chữ

-   **Nunito:** Tiêu đề và nội dung hiển thị thân thiện.
-   **Inter:** Nội dung, nhãn và thông tin kỹ thuật.

### 4.4. Quy chuẩn thành phần giao diện

-   Bo góc thẻ chính: 20--24dp.
-   Bo góc nút: khoảng 16dp.
-   Lề ngang màn hình: 20dp.
-   Vùng thao tác tối thiểu: 48dp.
-   Đảm bảo độ tương phản và hỗ trợ thay đổi kích thước chữ.
-   Hiệu ứng chuyển động nhẹ nhàng, không gây mất tập trung.

### 4.5. Thanh điều hướng chính

Sử dụng thanh điều hướng dưới cùng gồm 5 mục:

1.  Home -- Trang chủ
2.  Wardrobe -- Tủ đồ
3.  Stylist -- Phối đồ AI
4.  Try On -- Thử đồ
5.  Profile -- Cá nhân

Chức năng tìm kiếm sản phẩm thời trang trực tuyến được đặt trong mục
**Wardrobe**, không cần tạo tab riêng.

### 4.6. Ngôn ngữ và bản địa hóa

Ứng dụng phát hành bằng **Tiếng Anh và Tiếng Việt**.

-   Ngôn ngữ mặc định theo cài đặt thiết bị; nếu không phải tiếng Anh
    hoặc tiếng Việt thì dùng tiếng Anh.
-   Có nút chuyển ngôn ngữ ở màn hình chào mừng và trong **Cá nhân →
    Cài đặt**, áp dụng ngay không cần khởi động lại ứng dụng.
-   Toàn bộ chuỗi giao diện nằm trong resource
    (`values/strings.xml`, `values-vi/strings.xml`). Không hard-code chữ
    trong màn hình.
-   Giọng điệu ở mục 3.2 phải được thể hiện tự nhiên ở cả hai ngôn ngữ,
    không dịch máy móc theo giọng yêu cầu.
-   Ngày, số, số đo và đơn vị hiển thị theo ngôn ngữ đã chọn.
-   Nội dung do backend tạo (giải thích của AI, nhãn danh mục) được gọi
    kèm `Accept-Language` và trả về đúng ngôn ngữ khi được hỗ trợ.


------------------------------------------------------------------------

## 5. Các màn hình chính

### 5.1. Lần mở đầu và khai báo dần

-   Splash → vào thẳng **Trang chủ**. Không có wizard onboarding bắt
    buộc.
-   Khách mới bắt đầu với hồ sơ mẫu, avatar mẫu và sở thích mặc định để
    mọi màn hình dùng được ngay.
-   Ngôn ngữ lấy theo locale của thiết bị (Tiếng Anh hoặc Tiếng Việt) và
    có thể đổi bất cứ lúc nào.
-   Thông tin hồ sơ được thu thập sau, đúng ngữ cảnh, chỉ khi chức năng
    cần. Ví dụ:
    -   Vị trí → khi người dùng mở thời tiết hoặc yêu cầu gợi ý theo thời
        tiết.
    -   Hoàn cảnh và phong cách → trong Stylist khi tạo outfit.
    -   Ảnh, dáng người và số đo → khi người dùng tạo bản 3D lần đầu.
-   Chỉ lần tạo bản 3D đầu tiên mới có thể yêu cầu bổ sung thông tin còn
    thiếu trước khi tiếp tục. Các lời nhắc khác chỉ là tùy chọn và có thể
    bỏ qua.
-   Mỗi bước khai báo theo ngữ cảnh chỉ hỏi một câu, hiển thị tiến độ
    ("Chỉ còn 1 bước nữa thôi"), giải thích lợi ích trong một dòng và có
    **Để sau** khi có thể.
-   Thẻ **Hoàn thiện hồ sơ** trên Trang chủ và Cá nhân liệt kê các mục
    tùy chọn còn thiếu nhưng không chặn việc dùng app.


### 5.2. Trang chủ -- Home

Hiển thị:

-   Lời chào và lối tắt đến hồ sơ
-   Thời tiết hiện tại và tóm tắt dự báo
-   Bộ trang phục phù hợp nhất trong ngày
-   Nút **Try This Outfit**
-   Các lựa chọn hoàn cảnh: Work, School, Date, Party, Travel, Everyday
-   Các thẻ gợi ý outfit khác
-   Thẻ **Hoàn thiện hồ sơ** cho các mục tùy chọn còn thiếu, chỉ hiện khi
    thật sự cần

Trang chủ cần trả lời được câu hỏi: "Hôm nay tôi nên mặc gì?" Đây là màn
hình đầu tiên sau khi mở app và phải dùng được đầy đủ mà không cần khai
báo hồ sơ.


### 5.3. Tủ đồ -- Wardrobe

Chức năng:

-   Hiển thị quần áo dạng lưới và bộ lọc danh mục
-   Tìm kiếm theo tên, loại, màu sắc hoặc thẻ
-   Thêm quần áo bằng camera hoặc thư viện ảnh
-   Thêm sản phẩm từ danh mục thời trang ảo
-   Chỉnh sửa hoặc xóa món đồ
-   Tách nền ảnh khi có hỗ trợ
-   Phân biệt rõ quần áo thật người dùng sở hữu với sản phẩm ảo/trong
    danh mục

Các danh mục đề xuất:

-   Áo
-   Quần/váy
-   Váy liền
-   Áo khoác
-   Giày dép
-   Túi xách
-   Phụ kiện

### 5.4. Phối đồ AI -- AI Stylist

Thông tin đầu vào:

-   Hoàn cảnh sử dụng
-   Thời tiết hoặc thời gian dự kiến ra ngoài
-   Phong cách mong muốn
-   Mức độ trang trọng
-   Chỉ dùng đồ sẵn có hoặc kết hợp cả sản phẩm từ danh mục

Kết quả:

-   5--10 bộ trang phục gợi ý
-   Hình ảnh hoặc bản xem trước outfit
-   Giải thích ngắn gọn lý do phù hợp
-   Lưu vào yêu thích
-   Thử đồ
-   Thay một món đồ trong outfit

Hệ thống cần hạn chế việc liên tục đề xuất các bộ trang phục gần như
giống nhau.

### 5.5. Thử đồ ảo 3D -- 3D Virtual Try-On

Quy trình:

1.  Từ một outfit hoặc tab Try On, bấm **Tạo bản 3D**.
2.  Nếu thiếu thông tin cần thiết, hiển thị bước khai báo ngắn chỉ hỏi
    đúng thông tin cho bản 3D đó (ví dụ ảnh toàn thân hoặc dáng người cơ
    bản). Dùng lời nhắc kiểu "Chỉ còn 1 bước nữa thôi!" và cho **Để sau**
    với mục tùy chọn.
3.  Chọn hoặc tải ảnh cá nhân lên.
4.  Kiểm tra chất lượng và tính phù hợp của ảnh.
5.  Chọn outfit hoặc từng món quần áo.
6.  Bắt đầu tạo ảnh.
7.  Hiển thị tiến trình và trạng thái xử lý.
8.  Hiển thị ảnh xem trước dạng 3D.
9.  Cho phép thay món đồ và tạo lại ảnh.
10. Lưu hoặc xóa kết quả.

Bản 3D là **hình ảnh mô phỏng 3D do AI tạo**, không phải phòng thử đồ trực
tiếp và không được xem là dự đoán chính xác về kích cỡ hoặc độ vừa vặn.
Việc thay một món đồ có thể cần tạo ảnh lại; kết quả có thể không giữ được
mọi chi tiết của trang phục.

Ảnh cá nhân và thông tin vóc dáng chỉ được hỏi tại bước này, không hỏi khi
mới vào app.


### 5.6. Hồ sơ cá nhân -- Profile

Bao gồm:

-   Thông tin cơ bản
-   Nhóm tuổi
-   Số đo cơ thể (không bắt buộc)
-   Sở thích phong cách
-   Màu sắc yêu thích
-   Kiểu dáng và mức độ thoải mái ưu tiên
-   Ngôn ngữ (Tiếng Anh / Tiếng Việt)
-   Outfit đã lưu
-   Cài đặt quyền riêng tư và ảnh
-   Cài đặt tài khoản

------------------------------------------------------------------------

## 6. Các module chức năng

  -----------------------------------------------------------------------
  Mã module               Tên module              Trách nhiệm chính
  ----------------------- ----------------------- -----------------------
  AUTH                    Xác thực                Chế độ khách, liên kết
                                                  tài khoản, đăng
                                                  nhập/đăng xuất ở phiên
                                                  bản sau

  ONB                     Khai báo dần            Nhắc theo ngữ cảnh cho
                                                  ngôn ngữ, vị trí, phong
                                                  cách, avatar, ảnh và
                                                  thông tin vóc dáng chỉ
                                                  khi chức năng cần

  PROF                    Hồ sơ                   Thông tin cá nhân, số
                                                  đo tùy chọn, sở thích

  WTH                     Thời tiết               Thời tiết hiện tại, dữ
                                                  liệu theo giờ, dự báo,
                                                  bộ nhớ đệm, vị trí thủ
                                                  công

  WRD                     Tủ đồ                   Chụp/tải ảnh, phân
                                                  loại, chỉnh sửa, xóa,
                                                  tìm kiếm, xác định
                                                  nguồn

  CAT                     Danh mục                Tìm kiếm sản phẩm thời
                                                  trang trực tuyến và lưu
                                                  sản phẩm ảo

  STY                     Phối đồ AI              Tạo, xếp hạng, giải
                                                  thích, đa dạng hóa và
                                                  thay thế món đồ

  VTO                     Thử đồ ảo 3D            Tải ảnh, kiểm tra, tạo
                                                  ảnh xem trước 3D, theo
                                                  dõi trạng thái, lưu/xóa
                                                  kết quả

  COL                     Bộ sưu tập              Lịch sử outfit, yêu
                                                  thích, kết quả thử đồ
                                                  đã lưu
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 7. Yêu cầu chức năng

### 7.1. Xác thực

Trong bản thử nghiệm đầu tiên, sử dụng **Guest Mode -- Chế độ khách**.
Thiết kế cấu trúc dữ liệu để hồ sơ khách có thể được liên kết với tài
khoản đăng ký trong tương lai.

Guest Mode không được yêu cầu wizard khai báo. Phiên khách được tạo âm
thầm ở lần mở đầu và người dùng đi thẳng vào Trang chủ. Mức độ đầy đủ của
hồ sơ được theo dõi riêng và bổ sung dần.

Các lựa chọn ở giai đoạn sau:

-   Firebase Authentication
-   Đăng nhập bằng email/số điện thoại
-   Khôi phục và xác minh tài khoản

### 7.2. Thời tiết

Ứng dụng cần hỗ trợ:

-   Thời tiết hiện tại
-   Dự báo theo giờ
-   Dự báo nhiều ngày
-   Thời tiết theo vị trí
-   Chọn vị trí thủ công
-   Lưu tạm dữ liệu thời tiết
-   Gợi ý trang phục theo thời tiết

Nếu có thể, hãy sử dụng thời tiết dự kiến tại thời điểm người dùng ra
ngoài thay vì chỉ dựa vào thời tiết hiện tại.

### 7.3. Tủ đồ

Mỗi món đồ nên lưu các thông tin sau nếu có:

-   Tên
-   Danh mục
-   Hình ảnh
-   Màu sắc
-   Họa tiết
-   Mùa sử dụng
-   Thẻ phong cách
-   Mức độ trang trọng
-   Loại nguồn: `real`, `catalog` hoặc `virtual`
-   ID hồ sơ/người sở hữu
-   Thời gian tạo và cập nhật

### 7.4. Tạo outfit

Phiên bản đầu tiên có thể kết hợp thuật toán xếp hạng theo quy tắc với
mô hình AI để tạo giải thích tự nhiên và gợi ý phong phú hơn.

Trọng số xếp hạng ban đầu để thử nghiệm:

  Yếu tố                        Trọng số ban đầu
  --------------------------- ------------------
  Phù hợp thời tiết                         0.30
  Phù hợp phong cách                        0.25
  Phù hợp hoàn cảnh                         0.20
  Phù hợp sở thích/vóc dáng                 0.15
  Độ đa dạng outfit                         0.10

Đây chỉ là trọng số giả định ban đầu, chưa phải kết quả đã được kiểm
chứng. Cần điều chỉnh dựa trên phản hồi người dùng và kết quả đánh giá.

### 7.5. Danh mục thời trang trực tuyến

Có thể hỗ trợ:

-   Tìm kiếm bằng văn bản
-   Tìm sản phẩm tương tự bằng hình ảnh
-   Lọc theo màu sắc và danh mục
-   Khám phá sản phẩm tương tự
-   Lưu sản phẩm vào tủ đồ ảo

Cần sử dụng API được cấp phép, danh mục có quyền sử dụng hoặc nguồn dữ
liệu được cho phép. Không mặc định rằng có thể thu thập dữ liệu bằng
cách scrape mọi website bán hàng.

### 7.6. Quy trình xử lý thử đồ ảo 3D

1.  Nhận ảnh tải lên thông qua API bảo mật.
2.  Kiểm tra định dạng, dung lượng, kích thước và chất lượng ảnh.
3.  Xin sự đồng ý và xác nhận người dùng có quyền sử dụng ảnh.
4.  Chuẩn bị ảnh người và ảnh trang phục.
5.  Chạy mô hình/dịch vụ thử đồ ảo đã chọn.
6.  Kiểm tra chất lượng kết quả cơ bản.
7.  Lưu kết quả trong kho lưu trữ riêng tư.
8.  Trả về đường dẫn có kiểm soát truy cập và trạng thái xử lý.

Nên sử dụng tác vụ bất đồng bộ cho quá trình tạo ảnh. Ứng dụng Android
cần hiển thị các trạng thái như đang chờ, đang xử lý, hoàn thành và thất
bại.

### 7.7. Ngôn ngữ, bản địa hóa và nội dung chữ

-   Phát hành Tiếng Anh và Tiếng Việt ngay từ đầu. Cả hai ngang hàng:
    không màn hình nào chỉ có một ngôn ngữ.
-   Lưu chuỗi trong `values/strings.xml` (Tiếng Anh) và
    `values-vi/strings.xml` (Tiếng Việt).
-   Mặc định theo locale thiết bị; nếu không phải tiếng Anh hoặc tiếng
    Việt thì dùng tiếng Anh.
-   Có nút chuyển ngôn ngữ trong app, đổi giao diện ngay và ghi nhớ lựa
    chọn.
-   Áp dụng giọng điệu thân thiện ở mục 3.2 bằng cả hai ngôn ngữ cho mọi
    lời nhắc thiếu thông tin.
-   Gửi `Accept-Language` khi gọi API để phần giải thích của AI và nhãn
    hiển thị trả về đúng ngôn ngữ đã chọn.
-   Bản địa hóa định dạng ngày, giờ, số và số đo.
-   Kiểm tra cả hai ngôn ngữ về tràn chữ, xuống dòng và nút bị cắt.

------------------------------------------------------------------------

## 8. Kiến trúc công nghệ

### 8.1. Ứng dụng Android

Công nghệ đề xuất:

-   Kotlin
-   Jetpack Compose
-   Material 3
-   Navigation Compose
-   Retrofit hoặc Ktor Client để gọi API
-   Kotlin Coroutines và Flow
-   Room để lưu dữ liệu cục bộ khi cần
-   Coil để tải hình ảnh

Yêu cầu bản địa hóa:

-   `res/values/strings.xml` cho Tiếng Anh và `res/values-vi/strings.xml`
    cho Tiếng Việt.
-   Dùng `stringResource()` trong Compose, không hard-code chữ.
-   Lưu ngôn ngữ đã chọn trong DataStore và áp dụng qua
    `AppCompatDelegate` hoặc lớp bọc locale của Compose.
-   Đồng bộ ngôn ngữ với backend theo cài đặt của app.

Cấu trúc source Android đề xuất:

``` text
android/
└── app/
    └── src/main/
        ├── java/com/aifashionstylist/
        │   ├── core/
        │   │   ├── common/
        │   │   ├── network/
        │   │   ├── database/
        │   │   └── ui/theme/
        │   ├── data/
        │   │   ├── model/
        │   │   ├── repository/
        │   │   └── remote/
        │   ├── feature/
        │   │   ├── onboarding/
        │   │   ├── home/
        │   │   ├── wardrobe/
        │   │   ├── stylist/
        │   │   ├── tryon/
        │   │   ├── profile/
        │   │   └── collection/
        │   └── navigation/
        └── res/
```

Ban đầu nên sử dụng một Gradle app module. Chỉ tách thành nhiều Gradle
module khi quy mô source code đủ lớn và việc tách module mang lại lợi
ích rõ ràng.

### 8.2. Backend

Công nghệ đề xuất:

-   Python
-   FastAPI
-   Pydantic
-   SQLAlchemy
-   Alembic để quản lý migration
-   PostgreSQL
-   Redis tùy nhu cầu cache và điều phối tác vụ
-   Object Storage riêng tư để lưu ảnh tải lên và ảnh được tạo

Cấu trúc backend đề xuất:

``` text
backend/
├── app/
│   ├── main.py
│   ├── api/
│   │   └── v1/
│   ├── core/
│   ├── database/
│   ├── models/
│   ├── schemas/
│   ├── repositories/
│   ├── services/
│   └── ai/
├── tests/
├── alembic/
├── requirements.txt
└── .env.example
```

### 8.3. Các dịch vụ AI

-   Dùng LLM để tạo giải thích phối đồ tự nhiên và hỗ trợ hội thoại.
-   Dùng mô hình Vision để hiểu hình ảnh và trích xuất thuộc tính quần
    áo.
-   Dùng mô hình hoặc dịch vụ Virtual Try-On chuyên dụng để tạo ảnh thử
    đồ 3D.
-   Giữ toàn bộ API key bí mật ở backend, tuyệt đối không nhúng vào APK
    Android.
-   Không cố chạy mô hình tạo ảnh lớn trực tiếp trên điện thoại trong
    phiên bản đầu tiên.

------------------------------------------------------------------------

## 9. Thiết kế cơ sở dữ liệu

Các bảng/entity đề xuất:

-   `users`
-   `user_profiles`
-   `body_measurements`
-   `fashion_preferences`
-   `wardrobe`
-   `clothing_items`
-   `clothing_categories`
-   `outfits`
-   `outfit_items`
-   `weather_logs`
-   `recommendations`
-   `tryon_sessions`
-   `tryon_results`
-   `favorites`

Các quan hệ quan trọng:

-   Một người dùng có một hồ sơ và có thể sở hữu nhiều món đồ trong tủ
    đồ.
-   Một outfit chứa nhiều món quần áo.
-   Một recommendation thuộc về một người dùng và có thể tham chiếu đến
    một outfit.
-   Một phiên thử đồ thuộc về một người dùng và có thể tạo ra một hoặc
    nhiều kết quả.
-   Sản phẩm từ catalog phải được phân biệt với món đồ người dùng thực
    sự sở hữu.

------------------------------------------------------------------------

## 10. Thiết kế API

Đường dẫn gốc: `/api/v1`

  Phương thức   Endpoint                   Mục đích
  ------------- -------------------------- -------------------------------------
  GET           `/weather/current`         Lấy thời tiết hiện tại
  GET           `/weather/forecast`        Lấy dự báo thời tiết
  GET           `/profile`                 Lấy hồ sơ
  PUT           `/profile`                 Cập nhật hồ sơ
  GET           `/wardrobe`                Lấy danh sách tủ đồ
  POST          `/wardrobe/items`          Thêm món đồ
  PUT           `/wardrobe/items/{id}`     Cập nhật món đồ
  DELETE        `/wardrobe/items/{id}`     Xóa món đồ
  GET           `/catalog/search`          Tìm kiếm catalog trực tuyến
  POST          `/stylist/generate`        Tạo gợi ý outfit
  POST          `/stylist/replace-item`    Thay món đồ trong outfit
  POST          `/tryon/sessions`          Tạo phiên thử đồ
  GET           `/tryon/sessions/{id}`     Lấy trạng thái/kết quả phiên thử đồ
  GET           `/collections`             Lấy outfit đã lưu
  POST          `/collections/favorites`   Lưu outfit yêu thích

Tất cả endpoint phải kiểm tra dữ liệu đầu vào, quyền truy cập và quyền
sở hữu. Không cho phép người dùng truy cập tủ đồ hoặc ảnh riêng tư của
người khác chỉ bằng cách đoán ID.

Ngôn ngữ: client gửi `Accept-Language: en` hoặc `Accept-Language: vi`.
Backend dùng giá trị này cho thông báo, giải thích của AI và nhãn danh
mục. Nội dung do người dùng tạo không bị dịch.

Mức độ đầy đủ hồ sơ: trả về các trường tùy chọn còn thiếu để app nhắc
đúng ngữ cảnh trước khi tạo bản 3D, mà không chặn việc xem bình thường.

------------------------------------------------------------------------

## 11. Quyền riêng tư, bảo mật và an toàn

-   Chỉ yêu cầu quyền camera, thư viện ảnh và vị trí khi thực sự cần.
    Giải thích lợi ích trong một dòng và dùng giọng điệu tiến độ thân
    thiện.
-   Cho phép sử dụng ứng dụng mà không cần tải ảnh cá nhân.
-   Cung cấp avatar mẫu hoặc chế độ demo.
-   Sử dụng HTTPS cho toàn bộ giao tiếp mạng.
-   Lưu ảnh tải lên và ảnh được tạo trong vùng lưu trữ riêng tư.
-   Sử dụng signed URL có thời hạn ngắn hoặc cơ chế truy cập có xác
    thực.
-   Cung cấp chức năng xóa ảnh đã tải lên và kết quả thử đồ.
-   Hạn chế tối đa dữ liệu cá nhân được thu thập.
-   Không dùng ảnh cá nhân để huấn luyện mô hình nếu chưa có sự đồng ý
    rõ ràng và có hiểu biết của người dùng.
-   Áp dụng cơ chế đồng ý của phụ huynh và bảo vệ phù hợp với người chưa
    thành niên.
-   Mặc định không chia sẻ công khai.
-   Không lưu API key và thông tin xác thực của nhà cung cấp trong ứng
    dụng Android.
-   Giải thích rõ giới hạn của ảnh được tạo bởi AI.

------------------------------------------------------------------------

## 12. Trạng thái giao diện và xử lý lỗi

Mỗi màn hình quan trọng cần xử lý các trạng thái:

-   Đang tải
-   Chưa có dữ liệu
-   Thành công
-   Lỗi
-   Mất kết nối
-   Bị từ chối quyền truy cập
-   Đang tải ảnh lên
-   Đang xử lý
-   Tạo ảnh thất bại
-   Đã đạt giới hạn sử dụng
-   Thiếu thông tin (hiển thị như một bước tiến độ thân thiện, không phải
    lỗi)

Nếu AI xử lý lâu, cần hiển thị tiến trình rõ ràng và cho phép người dùng
rời màn hình rồi quay lại phiên xử lý.

Trạng thái thiếu thông tin phải theo giọng điệu ở mục 3.2 và có đủ cả
Tiếng Anh lẫn Tiếng Việt.

------------------------------------------------------------------------

## 13. Lộ trình phát triển

Kế hoạch 14 tuần có thể phù hợp với một nhóm nhỏ, với giả định dịch vụ
Virtual Try-On có thể được tích hợp thay vì tự xây dựng từ đầu.

  ------------------------------------------------------------------------
  Giai đoạn                                Thời gian Kết quả
  --------------------- ---------------------------- ---------------------
  Nền tảng                                 Tuần 1--2 Khung Android, design
                                                     system, navigation,
                                                     FastAPI, database

  Onboarding và giao                       Tuần 3--4 Trang chủ vào thẳng,
  diện chính                                         khai báo dần, Profile,
                                                     giao diện Wardrobe,
                                                     Guest Mode, chuỗi
                                                     Tiếng Anh/Tiếng Việt

  Thời tiết và tủ đồ                       Tuần 5--6 Tích hợp thời tiết,
                                                     tải ảnh từ camera/thư
                                                     viện, CRUD tủ đồ

  AI Stylist                               Tuần 7--8 Tạo outfit, xếp hạng,
                                                     giải thích, yêu thích

  Virtual Try-On                          Tuần 9--11 Tích hợp dịch vụ, tải
                                                     ảnh, xử lý bất đồng
                                                     bộ, hiển thị kết quả

  Kiểm thử và hoàn                       Tuần 12--13 Kiểm thử, hiệu năng,
  thiện                                              bảo mật, sửa lỗi

  Beta                                       Tuần 14 Bản beta, tài liệu,
                                                     thu thập phản hồi
  ------------------------------------------------------------------------

Nếu phát triển một mình, nên dự kiến khoảng 20--28 tuần hoặc lâu hơn,
tùy kinh nghiệm và nhà cung cấp dịch vụ thử đồ được lựa chọn.

### Phạm vi các phiên bản

**Phiên bản 1.0** - Guest Mode - Trang chủ vào thẳng với khai báo dần -
Tiếng Anh và Tiếng Việt - Thời tiết - Tủ đồ số - Gợi ý outfit bằng AI -
Thử đồ ảo 3D thông qua dịch vụ tích hợp - Yêu thích và lưu kết quả

**Phiên bản 1.1** - Cải thiện chức năng thay món đồ - Mở rộng tìm kiếm
catalog trực tuyến - Đăng ký và liên kết tài khoản - Cải thiện gợi ý dựa
trên phản hồi người dùng

**Phiên bản 2.0** - Trải nghiệm avatar 3D phong phú hơn - Khám phá mô
phỏng chất liệu/trang phục - Cá nhân hóa nâng cao và phân tích tủ đồ

------------------------------------------------------------------------

## 14. Chiến lược kiểm thử

### Kiểm thử Android

-   Lần mở đầu vào thẳng Trang chủ, không có bước khai báo bắt buộc
-   Lời nhắc khai báo chỉ xuất hiện khi chức năng cần
-   Lời nhắc thiếu thông tin dùng giọng tiến độ thân thiện
-   Độ phủ chuỗi và bố cục ở cả Tiếng Anh và Tiếng Việt
-   Chỉnh sửa hồ sơ
-   Thêm/sửa/xóa món đồ trong tủ
-   Trạng thái offline và quyền truy cập
-   Hoạt động tải ảnh
-   Điều hướng và khôi phục trạng thái màn hình

### Kiểm thử Backend

-   Kiểm tra dữ liệu API
-   Ranh giới xác thực và phân quyền
-   CRUD database
-   Kiểm tra quyền sở hữu dữ liệu
-   Lỗi từ nhà cung cấp thời tiết
-   Timeout và lỗi từ nhà cung cấp AI
-   Chuyển đổi trạng thái tác vụ thử đồ

### Đánh giá chất lượng AI

-   Mức độ phù hợp outfit với hoàn cảnh
-   Mức độ phù hợp với thời tiết
-   Mức độ nhất quán với sở thích
-   Độ đa dạng của các gợi ý
-   Độ chính xác khi nhận diện thuộc tính quần áo
-   Chất lượng ảnh thử đồ ảo

Không nên đánh giá chất lượng AI chỉ dựa trên việc API trả về HTTP 200.
Cần xây dựng bộ tình huống kiểm thử và tiêu chí đánh giá có thể được con
người xem xét.

------------------------------------------------------------------------

## 15. Các quyết định cần chốt trước khi bắt đầu Sprint 0

Cần xác nhận các lựa chọn sau trước khi triển khai:

### 1. Môi trường chạy Backend

-   Chạy FastAPI trực tiếp trên Windows.
-   Chạy trên máy chủ Cloud.
-   Chạy toàn bộ môi trường bằng Docker.

### 2. Cơ sở dữ liệu

-   PostgreSQL chạy bằng Docker.
-   PostgreSQL cài trực tiếp trên Windows.
-   Dùng SQLite tạm thời, sau đó chuyển sang PostgreSQL.

### 3. Thứ tự thiết kế và lập trình

-   Thiết kế toàn bộ 7 màn hình chính trước.
-   Làm Home và thanh điều hướng trước, sau đó mở rộng.
-   Vừa lập trình từng màn hình vừa hoàn thiện thiết kế.

### 4. Xác thực người dùng

-   Dùng Guest Mode trước.
-   Tích hợp Firebase Authentication ngay từ đầu.
-   Tự xây dựng đăng nhập email/số điện thoại bằng FastAPI.

### 5. Ngôn ngữ

-   Phát hành Tiếng Anh và Tiếng Việt cùng lúc, mặc định theo locale
    thiết bị.
-   Chỉ làm Tiếng Anh trước, thêm Tiếng Việt sau (không khuyến nghị).

### Cấu hình mặc định đề xuất cho bản thử nghiệm đầu tiên

-   Chạy FastAPI trực tiếp trên Windows.
-   Làm Home và thanh điều hướng trước, sau đó mở rộng từng màn hình.
-   Sử dụng Guest Mode.
-   Dùng PostgreSQL nếu môi trường đã sẵn sàng; nếu chưa, có thể tạm
    dùng SQLite và lên kế hoạch chuyển đổi.

------------------------------------------------------------------------

## 16. Tiêu chí hoàn thành bản thử nghiệm đầu tiên

Bản prototype được xem là đủ điều kiện đánh giá nội bộ khi:

-   Ứng dụng Android khởi động và điều hướng hoạt động.
-   Design system Cute Pastel được áp dụng nhất quán.
-   Khách mới vào thẳng Trang chủ, không có bước onboarding bắt buộc.
-   Thông tin hồ sơ còn thiếu chỉ được hỏi khi chức năng cần, với giọng
    điệu tiến độ thân thiện.
-   Người dùng có thể xem và chỉnh sửa hồ sơ cơ bản.
-   Người dùng có thể thêm, xem, sửa và xóa món đồ trong tủ.
-   Ứng dụng lấy được thông tin thời tiết hoặc hiển thị phương án dự
    phòng phù hợp.
-   Stylist có thể trả về danh sách outfit gợi ý.
-   Người dùng có thể lưu và xem lại outfit yêu thích.
-   Ứng dụng có thể tạo bản 3D, hiển thị trạng thái xử lý/kết quả và hỏi
    thông tin ảnh/vóc dáng còn thiếu đúng tại thời điểm đó.
-   Toàn bộ giao diện có đủ Tiếng Anh và Tiếng Việt, kèm nút chuyển ngôn
    ngữ trong app.
-   Backend kiểm tra dữ liệu đầu vào và quyền sở hữu dữ liệu.
-   Có hướng dẫn cài đặt để một lập trình viên khác có thể chạy dự án.
-   Các giới hạn AI và cách xử lý quyền riêng tư được ghi rõ.

------------------------------------------------------------------------

## 17. Các rủi ro chính của sản phẩm

  -----------------------------------------------------------------------
  Rủi ro                              Hướng xử lý
  ----------------------------------- -----------------------------------
  Chất lượng thử đồ ảo không đồng đều Tích hợp nhà cung cấp đã có sản
                                      phẩm; kiểm thử nhiều loại ảnh

  Tạo ảnh chậm hoặc tốn chi phí       Xử lý bất đồng bộ, giới hạn lượt
                                      dùng, cache và thông báo tiến trình

  Không lấy được dữ liệu thời tiết    Lưu cache gần nhất và cho phép chọn
                                      vị trí thủ công

  Bị giới hạn quyền truy cập dữ liệu  Dùng API được cấp phép và nguồn dữ
  catalog                             liệu hợp lệ

  Người dùng tải ảnh không phù hợp    Kiểm tra ảnh và hướng dẫn cách chụp

  Gợi ý bị lặp lại                    Bổ sung quy tắc đa dạng và thu thập
                                      phản hồi

  Lộ dữ liệu ảnh nhạy cảm             Lưu trữ riêng tư, kiểm soát truy
                                      cập, xóa dữ liệu và giới hạn thời
                                      gian lưu
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 18. Các bước triển khai tiếp theo

1.  Chốt 5 quyết định của Sprint 0.
2.  Tạo dự án Android bằng Kotlin và Jetpack Compose.
3.  Tạo bộ khung Backend bằng FastAPI.
4.  Thống nhất API contract và mô hình database.
5.  Xây dựng design tokens, thanh điều hướng dưới cùng và resource chuỗi
    Tiếng Anh/Tiếng Việt.
6.  Làm màn hình Home với dữ liệu mẫu, mở được ngay sau khi khởi động.
7.  Kết nối Android với backend chạy cục bộ.
8.  Hoàn thiện CRUD cho Wardrobe trước khi tích hợp các dịch vụ AI nâng
    cao.
9.  Thêm bước nhắc khai báo theo ngữ cảnh cho lần tạo bản 3D đầu tiên.

**Nguyên tắc triển khai quan trọng:** phát triển và kiểm thử theo từng
phần nhỏ có thể chạy được. Hãy đảm bảo phiên bản đầu tiên chạy ổn định
trên máy cá nhân trước khi bổ sung dịch vụ AI trả phí, xử lý ảnh phức
tạp hoặc hạ tầng Cloud.
