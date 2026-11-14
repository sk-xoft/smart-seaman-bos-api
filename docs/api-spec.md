# API Specification — Smart Seaman BOS API

เอกสารจาก static analysis ของ source code ปัจจุบัน ไม่ได้ยืนยันด้วยการเรียก API หรือฐานข้อมูลจริง ไม่มีการเปลี่ยนพฤติกรรมระบบ

## ภาพรวม

พบ **{len(eps)} endpoints ใน {len(counts)} controllers** นับ HTTP method + path ที่ประกาศใช้งาน ไม่รวมโค้ด comment, Swagger และ Actuator ที่ framework สร้างให้

| โมดูล | จำนวน |
|---|---:|
| AdminController | 7 |
| AppActivateController | 1 |
| AuthController | 3 |
| BannerController | 4 |
| CertificationController | 8 |
| CourseController | 5 |
| DocumentController | 6 |
| DocumentRenewalController | 2 |
| DocumentRequestController | 8 |
| GroupController | 6 |
| HomeController | 2 |
| MasterController | 8 |
| MenuController | 2 |
| NewsController | 8 |
| UserMobileProfileController | 8 |
| VoucherController | 4 |

## วิธีอ่านและข้อจำกัด

- R = SELECT/JOIN, C = INSERT, U = UPDATE, D = DELETE ตาม SQL ในเมธอดที่ไล่พบ การเรียกจริงขึ้นกับเงื่อนไขของ request
- รายการขั้นตอนแสดง service/repository method ตามลำดับที่พบในโค้ด รวม helper ที่ถูกเรียกต่อ ไม่ใช่ execution trace
- เงื่อนไขแสดง expression จากโค้ดเพื่อคงรายละเอียด validation และ branch; error แสดงรหัสหรือข้อความที่ implementation โยนจริง
- ตารางที่ไล่ไม่พบระบุไว้ชัดเจน ไม่ถือว่าไม่มีฐานข้อมูลโดยอัตโนมัติ การ dispatch ผ่าน event หรือ dynamic SQL ต้องอ่าน source เพิ่มเติม
- Full path รวม `/v1` เฉพาะ controller ที่สืบทอด BaseController; ไม่สมมติ deployment host

## พฤติกรรมส่วนกลาง

ดู [WebMvcConfig](../src/main/java/com/seaman/config/WebMvcConfig.java) และ [SecurityConfiguration](../src/main/java/com/seaman/config/SecurityConfiguration.java) สำหรับกฎ security จริง เส้น `/v1/**` ใช้ APIInterceptor และ AuthInterceptor ตามข้อยกเว้น มี bypass ชั่วคราวสำหรับ document request, document renewals และ user-mobile บางเส้น การยกเว้น interceptor ไม่ได้แปลว่า method ภายในทำงานโดยไม่ต้องมี user context เสมอไป

AuthInterceptor ตรวจ token/session และโหลด user; ตารางส่วนกลางของขั้นตอนนี้แสดงด้านล่าง แยกจากตารางธุรกิจของ endpoint:
- `SessionRepository.findById`: 
- `SessionRepository.updateStatus`: t_session
- `UserRepository.findByUsername`: 

## รายการ API

| # | Method | Path | Controller method |
|---:|---|---|---|
| 1 | POST | `/v1/list-admin` | `AdminController.login` |
| 2 | GET | `/v1/list-admin/{id}` | `AdminController.listCourseById` |
| 3 | POST | `/v1/admin/add` | `AdminController.createCourse` |
| 4 | POST | `/v1/admin/update` | `AdminController.updateCourse` |
| 5 | POST | `/v1/admin/delete` | `AdminController.deleteCourse` |
| 6 | GET | `/v1/profile/pic` | `AdminController.profilePicture` |
| 7 | POST | `/v1/admin/update-password` | `AdminController.deleteCourse` |
| 8 | POST | `/v1/list-course` | `CourseController.login` |
| 9 | POST | `/v1/course/add` | `CourseController.createCourse` |
| 10 | POST | `/v1/course/delete` | `CourseController.deleteCourse` |
| 11 | POST | `/v1/course/update` | `CourseController.updateCourse` |
| 12 | GET | `/v1/list-course/{id}` | `CourseController.listCourseById` |
| 13 | POST | `/v1/vouchers` | `VoucherController.voucherListAll` |
| 14 | POST | `/v1/vouchers/add` | `VoucherController.voucherCreate` |
| 15 | DELETE | `/v1/vouchers/delete` | `VoucherController.voucherDelete` |
| 16 | GET | `/v1/vouchers/detail/{id}` | `VoucherController.listVoucherById` |
| 17 | GET | `/v1/document-request` | `DocumentRequestController.getDocumentRequest` |
| 18 | GET | `/v1/document-request-detail` | `DocumentRequestController.getDocumentRequestDetail` |
| 19 | POST | `/v1/document-request-inspection` | `DocumentRequestController.saveDocumentRequestInspection` |
| 20 | POST | `/v1/document-request-action/{requestNo}/{action}` | `DocumentRequestController.updateDocumentRequestStatus` |
| 21 | POST | `/v1/document-request-dept-result` | `DocumentRequestController.saveDocumentDeptResult` |
| 22 | POST | `/v1/document-request-pickup-action` | `DocumentRequestController.saveDocumentPickupAction` |
| 23 | POST | `/v1/document-request-attachment-upload` | `DocumentRequestController.uploadDocumentRequestAttachment` |
| 24 | GET | `/v1/document-request-attachment-file` | `DocumentRequestController.getDocumentRequestAttachmentFile` |
| 25 | GET | `/.well-known/assetlinks.json` | `AppActivateController.getRadarData` |
| 26 | POST | `/v1/list-form` | `DocumentController.login` |
| 27 | POST | `/v1/form/add` | `DocumentController.createCourse` |
| 28 | POST | `/v1/form/update` | `DocumentController.updateCourse` |
| 29 | POST | `/v1/form/delete` | `DocumentController.deleteCourse` |
| 30 | GET | `/v1/list-form/{id}` | `DocumentController.listFormById` |
| 31 | GET | `/v1/from-download` | `DocumentController.getImage` |
| 32 | POST | `/v1/list-news` | `NewsController.listNews` |
| 33 | POST | `/v1/news/add` | `NewsController.createNews` |
| 34 | POST | `/v1/news/add/manual` | `NewsController.createNewsManual` |
| 35 | POST | `/v1/news/update` | `NewsController.updateCourse` |
| 36 | POST | `/v1/news/delete` | `NewsController.deleteCourse` |
| 37 | GET | `/v1/list-news/{id}` | `NewsController.listFormById` |
| 38 | POST | `/v1/send-noti/news` | `NewsController.sendNotiNews` |
| 39 | GET | `/v1/news/preview/{id}` | `NewsController.previewNews` |
| 40 | POST | `/v1/login` | `AuthController.login` |
| 41 | POST | `/v1/register` | `AuthController.register` |
| 42 | GET | `/v1/profile` | `AuthController.profile` |
| 43 | GET | `/v1/master` | `MasterController.master` |
| 44 | GET | `/v1/master/schools` | `MasterController.masterSchools` |
| 45 | GET | `/v1/master/companys` | `MasterController.masterCompanys` |
| 46 | GET | `/v1/master/course-name` | `MasterController.masterCourse` |
| 47 | GET | `/v1/master/group-name` | `MasterController.masterGroup` |
| 48 | GET | `/v1/master/menu` | `MasterController.masterMenu` |
| 49 | GET | `/v1/master/documents` | `MasterController.masterDocumentsName` |
| 50 | GET | `/v1/master/company` | `MasterController.masterCompany` |
| 51 | POST | `/v1/list-menu` | `MenuController.login` |
| 52 | POST | `/v1/get-authorised` | `MenuController.getAuthorised` |
| 53 | POST | `/v1/user-mobile/list` | `CertificationController.listNews` |
| 54 | POST | `/v1/cert-type-cot` | `CertificationController.documentListCot` |
| 55 | POST | `/v1/cert-type-document` | `CertificationController.documentListDocument` |
| 56 | GET | `/v1/cert-user-preview` | `CertificationController.getImage` |
| 57 | POST | `/v1/documents/certification/create` | `CertificationController.documentCreate` |
| 58 | POST | `/v1/documents/certification/update` | `CertificationController.documentUpdate` |
| 59 | DELETE | `/v1/documents/certification/delete` | `CertificationController.documentDelete` |
| 60 | GET | `/v1/documents/certification/edit` | `CertificationController.documentEdit` |
| 61 | GET | `/` | `HomeController.index` |
| 62 | GET | `/health` | `HomeController.health` |
| 63 | GET | `/v1/user-mobile/profile` | `UserMobileProfileController.profile` |
| 64 | GET | `/v1/user-mobile/profile/image` | `UserMobileProfileController.getImage` |
| 65 | GET | `/v1/get-all-user` | `UserMobileProfileController.countAllUser` |
| 66 | GET | `/v1/get-less-three` | `UserMobileProfileController.getLessThanThree` |
| 67 | GET | `/v1/get-less-six` | `UserMobileProfileController.getLessThanSix` |
| 68 | GET | `/v1/get-less-year` | `UserMobileProfileController.getLessThanYear` |
| 69 | POST | `/v1/list-mobile-user/{id}` | `UserMobileProfileController.listCourseById` |
| 70 | GET | `/v1/smartseaman-code-list` | `UserMobileProfileController.listSmartSeaman` |
| 71 | GET | `/v1/document-renewals/{requestNo}` | `DocumentRenewalController.detail` |
| 72 | GET | `/v1/document-renewals/{requestNo}/tracking` | `DocumentRenewalController.tracking` |
| 73 | POST | `/v1/list-banner` | `BannerController.listBanner` |
| 74 | POST | `/v1/banner/add` | `BannerController.createBanner` |
| 75 | POST | `/v1/banner/delete` | `BannerController.deleteCourse` |
| 76 | GET | `/v1/banner/preview/{id}` | `BannerController.previewBanner` |
| 77 | POST | `/v1/list-group` | `GroupController.login` |
| 78 | GET | `/v1/list-group/{id}` | `GroupController.listCourseById` |
| 79 | POST | `/v1/group/add` | `GroupController.createCourse` |
| 80 | POST | `/v1/group/update` | `GroupController.updateCourse` |
| 81 | POST | `/v1/group/delete` | `GroupController.deleteCourse` |
| 82 | POST | `/v1/group/add-detail` | `GroupController.createGroupRole` |

## 1. POST `/v1/list-admin`

ต้นทาง: [AdminController.login](../src/main/java/com/seaman/controller/AdminController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody AdminRequest request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminService.getAllAdmin` — เงื่อนไข: `startNum < 0) {`; `item.getProfilePicture()!=null){`; `existBool){`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, " {size} can not more than {lastNum}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminRepository.listAllAdmin` — เงื่อนไข: `request.getAdminUserId() != null) {`; `request.getGroupId() != null) {`; `request.getCompanyCode() != null) {`; `request.getUsername() != null) {`; `request.getUserStatus() != null) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminRepository.listAllAdminCount` — เงื่อนไข: `request.getAdminUserId() != null) {`; `request.getGroupId() != null) {`; `request.getCompanyCode() != null) {`; `request.getUsername() != null) {`; `request.getUserStatus() != null) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminRepository.getTotalData`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_admin_users` | R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3 (ขึ้นกับ branch ที่เรียก)

## 2. GET `/v1/list-admin/{id}`

ต้นทาง: [AdminController.listCourseById](../src/main/java/com/seaman/controller/AdminController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @PathVariable String id
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminService.getAdminById` — เงื่อนไข: `rs.getProfilePicture()!=null || !rs.getProfilePicture().equals("") ){`; `existBool){`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminRepository.listAdminById` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "Admin User ID does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3 (ขึ้นกับ branch ที่เรียก)

## 3. POST `/v1/admin/add`

ต้นทาง: [AdminController.createCourse](../src/main/java/com/seaman/controller/AdminController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody AdminRequest request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminService.insertAdmin` — เงื่อนไข: `adminRepository.listAdminByUsername(request.getUsername())) {`; `adminRepository.insertAdmin(entity)) {`; `!"".equals(request.getPictureFromFile()) || null != request.getPictureFromFile()) {`
  - Error: `BusinessException(AppStatus.USERNAME_IS_EXISTING, "")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `FrameworkUtils.generateUUID`
- `AdminRepository.listAdminByUsername` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminRepository.insertAdmin` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminRepository.getMaxId`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_admin_users` | R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3 (ขึ้นกับ branch ที่เรียก)

## 4. POST `/v1/admin/update`

ต้นทาง: [AdminController.updateCourse](../src/main/java/com/seaman/controller/AdminController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody AdminRequest request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminService.updateAdmin` — เงื่อนไข: `adminRepository.listAdminByUsername(request.getUsername())) {`; `adminRepository.updateAdmin(request, username)) {`; `null != request.getPictureFromFile()){`; `!"".equals(request.getPictureFromFile()) ) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, " Cannot be use '" + request.getUsername() + "' because Username already exist. ")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminRepository.listAdminByUsername` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminRepository.listAdminById` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "Admin User ID does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminRepository.updateAdmin` — เงื่อนไข: `request.getAdminUUID() != null) {`; `request.getGroupId() != null) {`; `request.getUsername() != null) {`; `request.getFirstName() != null) {`; `request.getLastName() != null) {`; `request.getCompanyCode() != null) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "{adminUserId} does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_admin_users` | R, U |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3 (ขึ้นกับ branch ที่เรียก)

## 5. POST `/v1/admin/delete`

ต้นทาง: [AdminController.deleteCourse](../src/main/java/com/seaman/controller/AdminController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody AdminRequest request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminService.deleteAdmin` — เงื่อนไข: `adminRepository.listAdminById(formId.toString()) != null) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminRepository.listAdminById` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "Admin User ID does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminRepository.deleteAdmin` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminService.updatePassword` — เงื่อนไข: `usersEntityOptional.isEmpty()) {`; `request.getConfirmPassword().equals(request.getNewPassword())) {`; `!this.matchPassword(request.getOldPassword(), usersEntityDB.getPassword())) {`; `username.equals(request.getUsername())){`
  - Error: `BusinessException(AppStatus.EXCEPTION_USERNAME_PASSWORD_INCORRECT, "")`
  - Error: `BusinessException(AppStatus.EXCEPTION_USERNAME_PASSWORD_INCORRECT, "")`
  - Error: `BusinessException(AppStatus.PASSWORD_IS_MATCH, "")`
- `UserRepository.findByUsername` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserRepository.changePassword` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_admin_users` | D, U |

## 6. GET `/v1/profile/pic`

ต้นทาง: [AdminController.profilePicture](../src/main/java/com/seaman/controller/AdminController.java)

**Input / signature**

```java
(ไม่มี parameter)
```

**Business logic และการเรียกต่อ**

- `AdminService.getProfilePic` — เงื่อนไข: `existBool){`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3 (ขึ้นกับ branch ที่เรียก)

## 7. POST `/v1/admin/update-password`

ต้นทาง: [AdminController.deleteCourse](../src/main/java/com/seaman/controller/AdminController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody AdminRequest request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminService.deleteAdmin` — เงื่อนไข: `adminRepository.listAdminById(formId.toString()) != null) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminRepository.listAdminById` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "Admin User ID does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminRepository.deleteAdmin` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AdminService.updatePassword` — เงื่อนไข: `usersEntityOptional.isEmpty()) {`; `request.getConfirmPassword().equals(request.getNewPassword())) {`; `!this.matchPassword(request.getOldPassword(), usersEntityDB.getPassword())) {`; `username.equals(request.getUsername())){`
  - Error: `BusinessException(AppStatus.EXCEPTION_USERNAME_PASSWORD_INCORRECT, "")`
  - Error: `BusinessException(AppStatus.EXCEPTION_USERNAME_PASSWORD_INCORRECT, "")`
  - Error: `BusinessException(AppStatus.PASSWORD_IS_MATCH, "")`
- `UserRepository.findByUsername` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserRepository.changePassword` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_admin_users` | D, U |

## 8. POST `/v1/list-course`

ต้นทาง: [CourseController.login](../src/main/java/com/seaman/controller/CourseController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody CourseRq courseRq
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CourseService.getAllCourse` — เงื่อนไข: `lastNum < 0){`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL," {size} can not more than {lastNum}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CourseRepository.listAllCourse` — เงื่อนไข: `courseCode !=null){`; `schoolCode !=null){`; `courseCode !=null & schoolCode!=null){`; `courseCode!=null & schoolCode==null){`; `schoolCode!=null & courseCode ==null  ){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CourseRepository.listAllCourseCount` — เงื่อนไข: `courseCode !=null){`; `schoolCode !=null){`; `courseCode !=null & schoolCode!=null){`; `courseCode!=null & schoolCode==null){`; `schoolCode!=null & courseCode ==null  ){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CourseRepository.getTotalData`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 9. POST `/v1/course/add`

ต้นทาง: [CourseController.createCourse](../src/main/java/com/seaman/controller/CourseController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody CourseRq request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CourseService.createCourse` — เงื่อนไข: `courseRepository.insert(entity)) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CourseRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CourseRepository.getMaxId`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 10. POST `/v1/course/delete`

ต้นทาง: [CourseController.deleteCourse](../src/main/java/com/seaman/controller/CourseController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody CourseRq request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CourseService.deleteCourse` — เงื่อนไข: `courseRepository.listCourseById(courseId)!=null){`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CourseRepository.listCourseById` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "Course ID does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CourseRepository.delete` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 11. POST `/v1/course/update`

ต้นทาง: [CourseController.updateCourse](../src/main/java/com/seaman/controller/CourseController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody CourseRq request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CourseService.updateCourse`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CourseRepository.update` — เงื่อนไข: `course.getCourseCode()!=null){`; `course.getCourseSchoolCode()!=null){`; `course.getCourseType()!=null){`; `course.getCourseOnlineDate()!=null){`; `course.getCourseOnsiteDate()!=null){`; `course.getCourseTotalDays()!=null){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "courseId does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 12. GET `/v1/list-course/{id}`

ต้นทาง: [CourseController.listCourseById](../src/main/java/com/seaman/controller/CourseController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @PathVariable String id
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CourseService.getCourseById`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CourseRepository.listCourseById` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "Course ID does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 13. POST `/v1/vouchers`

ต้นทาง: [VoucherController.voucherListAll](../src/main/java/com/seaman/controller/VoucherController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody VoucherRequest request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `VoucherService.voucherAll` — เงื่อนไข: `startNum < 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, " {size} can not more than {lastNum}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `VoucherRepository.getTotalRecord`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `VoucherRepository.findAll` — เงื่อนไข: `null != request.getVoucherTitle() && !request.getVoucherTitle().equals("")) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `VoucherRepository.findAllCount` — เงื่อนไข: `null != request.getVoucherTitle() && !request.getVoucherTitle().equals("")) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `VoucherRepository.findSmartSeamanId`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_voucher_details` | R |
| `m_vouchers` | R |

## 14. POST `/v1/vouchers/add`

ต้นทาง: [VoucherController.voucherCreate](../src/main/java/com/seaman/controller/VoucherController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody VoucherRequest request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `VoucherService.insertVoucher` — เงื่อนไข: `!"".equals(request.getVoucherType()) && "PERSONAL".equals(request.getVoucherType())){`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `FrameworkUtils.generateUUID`
- `VoucherRepository.insertVoucher` — เงื่อนไข: `rowAffected == 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `VoucherRepository.insertVoucherDetail` — เงื่อนไข: `rowAffected != 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileRepository.findTokenUserMobile` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationService.sendNotification`
- `SendNotificationService.sendNotification` — เงื่อนไข: `null != fcmNotificationEntity) {`
- `FcmRepository.findAllAccountHaveFcmByUuid` — เงื่อนไข: `!listRecord.isEmpty()){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.insert` — เงื่อนไข: `rowAffected == 0){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.countNotificationByMUUID`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GlobalEventPublisher.publishSenderFcmNotification`
- `SendNotificationService.senderFcmNews`
- `FcmRepository.findAllAccountHaveFCM`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_fcm_notifications` | R |
| `m_mobile_users` | R |
| `m_send_notifications` | C, R |
| `m_voucher_details` | C |
| `m_vouchers` | C |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3, Event publisher, Notification (ขึ้นกับ branch ที่เรียก)

## 15. DELETE `/v1/vouchers/delete`

ต้นทาง: [VoucherController.voucherDelete](../src/main/java/com/seaman/controller/VoucherController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @RequestParam("voucherId") String voucherId
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `VoucherService.deleteVoucher` — เงื่อนไข: `!"".equals(entity.getVoucherType()) && "PERSONAL".equals(entity.getVoucherType())){`; `isDelete > 0 ){`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `VoucherRepository.findById` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "{voucher_id} does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `VoucherRepository.deleteVoucher`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `VoucherRepository.deleteVoucherDetails`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.deleteNotiWhenNotFound` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_send_notifications` | D |
| `m_voucher_details` | D |
| `m_vouchers` | D, R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3, Notification (ขึ้นกับ branch ที่เรียก)

## 16. GET `/v1/vouchers/detail/{id}`

ต้นทาง: [VoucherController.listVoucherById](../src/main/java/com/seaman/controller/VoucherController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @PathVariable String id
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

**ข้อสังเกต:** implementation ส่ง `voucherService` เป็น response data โดยไม่ได้เรียก `findById`; จึงไม่ระบุว่ามีการอ่าน voucher table ในเส้นนี้

## 17. GET `/v1/document-request`

ต้นทาง: [DocumentRequestController.getDocumentRequest](../src/main/java/com/seaman/controller/DocumentRequestController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @RequestParam("size") Integer size, @RequestParam("lastNum") Integer lastNum, @RequestParam(value = "status", required = false) String status, @RequestParam(value = "mobile_user_smart_seaman_id", required = false) String mobileUserSmartSeamanId, @RequestParam(value = "mobile_user_first_name", required = false) String mobileUserFirstName, @RequestParam(value = "requestNo", required = false) String requestNo
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.getAllDocumentRequest` — เงื่อนไข: `size == null || lastNum == null || size <= 0 || lastNum <= 0) {`; `startNum < 0) {`; `statusFilter != null && statusFilter.isEmpty()) {`; `smartSeamanIdFilter != null && smartSeamanIdFilter.isEmpty()) {`; `firstNameFilter != null && firstNameFilter.isEmpty()) {`; `requestNoFilter != null && requestNoFilter.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "{size} and {lastNum} must be greater than 0.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "{size} can not more than {lastNum}.")`
- `DocumentRequestRepository.findAll` — เงื่อนไข: `"ยกเลิก".equals(status)) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.appendFilters` — เงื่อนไข: `status != null && !status.trim().isEmpty()) {`; `smartSeamanId != null && !smartSeamanId.trim().isEmpty()) {`; `firstName != null && !firstName.trim().isEmpty()) {`; `requestNo != null && !requestNo.trim().isEmpty()) {`
- `DocumentRequestRepository.countAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.countByStatus`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 18. GET `/v1/document-request-detail`

ต้นทาง: [DocumentRequestController.getDocumentRequestDetail](../src/main/java/com/seaman/controller/DocumentRequestController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @RequestParam(value = "requestNo") String requestNo
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.getDocumentRequestDetail` — เงื่อนไข: `requestNoFilter != null && requestNoFilter.isEmpty()) {`; `requestNoFilter == null) {`; `requestSummary != null) {`; `summaryMobileUuid != null) {`; `(profileMobileUserUuid == null || profileMobileUserUuid.isEmpty()) && !detailItems.isEmpty()) {`; `requestSummary != null) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Please provide {requestNo}.")`
- `DocumentRequestRepository.findDetailItemsByRequestNo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.findLatestDepartmentSubmissionInfo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.findLatestDepartmentResultInfo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.findLatestDepartmentReceiveInfo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.findLatestDeliveryInfo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.findLatestDeliveryTransactionInfo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.findMobileUserProfile` — เงื่อนไข: `profiles.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.ensureDeliveryAddress` — เงื่อนไข: `deliveryAddress != null) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.findDeliveryAddress` — เงื่อนไข: `deliveryAddressList.isEmpty()) {`
- `DocumentRequestRepository.insertDeliveryAddress` — เงื่อนไข: `insertedRows > 0) {`
- `DocumentRequestService.resolveRequestSummary`
- `DocumentRequestRepository.findDocumentRequestSummaryByRequestNo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.mergeDeliveryInfo` — เงื่อนไข: `(deliveryInfo == null || deliveryInfo.isEmpty()) && (deliveryTx == null || deliveryTx.isEmpty())) {`; `deliveryInfo != null) {`; `deliveryTx != null) {`; `isBlank(merged.get("shipped_recorded_at")) && !isBlank(deliveryTx.get("actioned_at"))) {`; `isBlank(merged.get("shipped_by")) && !isBlank(deliveryTx.get("actioned_by"))) {`; `isBlank(merged.get("shipped_by_username")) && !isBlank(deliveryTx.get("actioned_by_username"))) {`
- `DocumentRequestService.isBlank`
- `DocumentRequestService.parseDeliveryNote` — เงื่อนไข: `noteObj == null) {`; `note.trim().isEmpty()) {`; `part == null || part.trim().isEmpty()) {`; `pair.length != 2) {`; `key.isEmpty() || value.isEmpty()) {`; `"trackingNo".equals(key)) {`
- `DocumentRequestService.toDate` — เงื่อนไข: `value == null) {`; `value instanceof Date) {`; `value instanceof Timestamp) {`; `value instanceof LocalDateTime) {`; `value instanceof String) {`
- `DocumentRequestService.buildStepper` — เงื่อนไข: `containsAny(statusSignal, "จัดส่งสำเร็จ", "DELIVERED", "DELIVERY_SUCCESS", "SHIPPING_SUCCESS")) {`; `containsAny(statusSignal, "กำลังจัดส่ง", "อยู่ระหว่างจัดส่ง", "OUT_FOR_DELIVERY", "IN_TRANSIT", "SHIPPING")) {`; `containsAny(statusSignal, "รอรับเอกสารจากกรม", "PENDING_DEPARTMENT_PICKUP")) {`; `containsAny(statusSignal, "รอผลกรมเจ้าท่า", "PENDING_DEPARTMENT_RESULT")) {`; `statusCode.isEmpty()) {`
- `DocumentRequestRepository.findDocumentStatusMasterForStepper` — เงื่อนไข: `orderColumn != null) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.findDocumentStatusOrderColumn` — เงื่อนไข: `i > 0) {`; `columns.isEmpty()) {`
- `DocumentRequestService.findCurrentStatusIndex` — เงื่อนไข: `statusMaster == null || statusMaster.isEmpty()) {`; `statusIdObj != null && String.valueOf(statusIdObj).equalsIgnoreCase(currentStatusId)) {`; `statusNameEnObj != null && String.valueOf(statusNameEnObj).equalsIgnoreCase(currentStatusNameEn)) {`; `statusNameThObj != null && String.valueOf(statusNameThObj).equalsIgnoreCase(currentStatusNameTh)) {`
- `DocumentRequestService.containsAny` — เงื่อนไข: `value.contains(keyword)) {`
- `DocumentRequestService.toUpperSnakeCase` — เงื่อนไข: `value == null) {`; `normalized.isEmpty()) {`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `districts` | R |
| `information_schema.columns` | R |
| `m_admin_users` | R |
| `m_delivery` | R |
| `m_delivery_address` | C, R |
| `m_document_master_request_item` | R |
| `m_document_request` | R |
| `m_document_request_items` | R |
| `m_document_setting_requires` | R |
| `m_document_status` | R |
| `m_document_transaction` | R |
| `m_documents` | R |
| `m_mobile_users` | R |
| `provinces` | R |
| `subdistricts` | R |

## 19. POST `/v1/document-request-inspection`

ต้นทาง: [DocumentRequestController.saveDocumentRequestInspection](../src/main/java/com/seaman/controller/DocumentRequestController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody DocumentInspectionSaveRequest request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.saveDocumentRequestInspection` — เงื่อนไข: `requestNo == null || requestNo.isEmpty()) {`; `inspections == null || inspections.isEmpty()) {`; `requestSummary == null) {`; `updatedRows != normalizedInspections.size()) {`; `inspectionChanged) {`; `notificationBody != null) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Please provide {requestNo}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Please provide inspection list.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Document request not found.")`
- `DocumentRequestRepository.findDetailItemsByRequestNo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.updateInspectionResults` — เงื่อนไข: `inspections == null || inspections.isEmpty()) {`; `targetCount == null || targetCount != inspections.size()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.toApproveStatus` — เงื่อนไข: `checkResult == null || checkResult.trim().isEmpty()) {`; `"pass".equals(normalized)) {`; `"fix".equals(normalized)) {`
- `DocumentRequestRepository.areAllRequiredDocumentItemsPassed`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.resolveRequestSummary`
- `DocumentRequestRepository.findDocumentRequestSummaryByRequestNo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.normalizeInspections` — เงื่อนไข: `item == null || item.getSortOrder() == null) {`; `!checkResult.isEmpty() && !"pass".equals(checkResult) && !"fix".equals(checkResult)) {`; `"fix".equals(checkResult) && checkNote.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Each inspection item requires {sortOrder}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "{checkResult} supports only pass/fix.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "{checkNote} is required when {checkResult}=fix.")`
- `DocumentRequestService.hasInspectionChanged` — เงื่อนไข: `previousItems != null) {`; `!Objects.equals(previousResult, currentResult) || !Objects.equals(previousNote, currentNote)) {`
- `DocumentRequestService.normalizedInspectionValue`
- `DocumentRequestService.normalizedInspectionNote`
- `DocumentRequestService.resolveCheckedBy` — เงื่อนไข: `user != null) {`; `user.getUsername() != null && !user.getUsername().trim().isEmpty()) {`; `user.getAdminUuid() != null && !user.getAdminUuid().trim().isEmpty()) {`
- `DocumentRequestService.resolveAuthenticatedUser` — เงื่อนไข: `userObj instanceof UsersEntity) {`; `authentication == null || !authentication.isAuthenticated()) {`; `username == null || username.trim().isEmpty() || "anonymousUser".equals(username)) {`
- `UserRepository.findByUsername` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.stringValue` — เงื่อนไข: `value == null || String.valueOf(value).trim().isEmpty()) {`
- `DocumentRequestService.buildInspectionNotificationBody` — เงื่อนไข: `previousItems != null) {`; `includedSortOrders.contains(inspection.getSortOrder())) {`; `resultLines.isEmpty()) {`; `body.length() + line.length() > MAX_NOTIFICATION_BODY_LENGTH) {`; `body.length() > bodyLimit) {`
- `DocumentRequestService.addInspectionResultLine` — เงื่อนไข: `result.isEmpty()) {`
- `DocumentRequestService.registerNotificationAfterCommit` — เงื่อนไข: `mobileUserUuid == null || mobileUserUuid.trim().isEmpty()) {`; `!TransactionSynchronizationManager.isSynchronizationActive()`
- `SendNotificationService.sendNotification`
- `SendNotificationService.sendNotification` — เงื่อนไข: `null != fcmNotificationEntity) {`
- `FcmRepository.findAllAccountHaveFcmByUuid` — เงื่อนไข: `!listRecord.isEmpty()){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.insert` — เงื่อนไข: `rowAffected == 0){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.countNotificationByMUUID`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GlobalEventPublisher.publishSenderFcmNotification`
- `DocumentRequestService.afterCommit`
- `DocumentRequestService.afterCommit` — เงื่อนไข: `previousStoredPath != null && !previousStoredPath.trim().isEmpty()) {`; `!newKey.equals(previous.key)) {`
- `DocumentRequestService.parseStoredObjectLocation` — เงื่อนไข: `normalized.startsWith("/")) {`; `normalized.isEmpty()) {`; `key.trim().isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Invalid attachment file path.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Invalid attachment file path.")`
- `DocumentRequestService.safeDeleteObject`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_document_master_request_item` | R |
| `m_document_request` | R |
| `m_document_request_items` | C, R |
| `m_document_setting_requires` | R |
| `m_document_status` | R |
| `m_documents` | R |
| `m_fcm_notifications` | R |
| `m_mobile_users` | R |
| `m_send_notifications` | C, R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3, Event publisher, Notification (ขึ้นกับ branch ที่เรียก)

## 20. POST `/v1/document-request-action/{requestNo}/{action}`

ต้นทาง: [DocumentRequestController.updateDocumentRequestStatus](../src/main/java/com/seaman/controller/DocumentRequestController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @PathVariable("requestNo") String requestNo, @PathVariable("action") String action
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.updateDocumentRequestStatus` — เงื่อนไข: `requestNoFilter == null || requestNoFilter.isEmpty()) {`; `actionFilter == null || actionFilter.isEmpty()) {`; `requestSummary == null) {`; `statusId == null || statusId.isEmpty()) {`; `updatedRows <= 0) {`; `requestId != null && !requestId.trim().isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Please provide {requestNo}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Please provide {action}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Document request not found.")`
- `DocumentRequestRepository.findDocumentStatusIdByThaiName`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.updateDocumentRequestStatus`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.insertDocumentTransaction`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.resolveDocumentStatusCode` — เงื่อนไข: `statusId == null) {`; `codes.isEmpty() || codes.get(0) == null || codes.get(0).trim().isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "Can not resolve document status code.")`
- `DocumentRequestRepository.findDetailItemsByRequestNo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.resolveRequestSummary`
- `DocumentRequestRepository.findDocumentRequestSummaryByRequestNo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.resolveActionedBy` — เงื่อนไข: `user != null) {`; `user.getAdminUuid() != null && !user.getAdminUuid().trim().isEmpty()) {`
- `DocumentRequestService.resolveAuthenticatedUser` — เงื่อนไข: `userObj instanceof UsersEntity) {`; `authentication == null || !authentication.isAuthenticated()) {`; `username == null || username.trim().isEmpty() || "anonymousUser".equals(username)) {`
- `UserRepository.findByUsername` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.stringValue` — เงื่อนไข: `value == null || String.valueOf(value).trim().isEmpty()) {`
- `DocumentRequestService.buildCorrectionRequiredNotificationBody` — เงื่อนไข: `items != null) {`; `!"fix".equals(result)) {`
- `DocumentRequestService.normalizedInspectionValue`
- `DocumentRequestService.normalizedInspectionNote`
- `DocumentRequestService.appendNotificationLines` — เงื่อนไข: `body.length() + line.length() > MAX_NOTIFICATION_BODY_LENGTH) {`; `body.length() > bodyLimit) {`
- `DocumentRequestService.registerNotificationAfterCommit` — เงื่อนไข: `mobileUserUuid == null || mobileUserUuid.trim().isEmpty()) {`; `!TransactionSynchronizationManager.isSynchronizationActive()`
- `SendNotificationService.sendNotification`
- `SendNotificationService.sendNotification` — เงื่อนไข: `null != fcmNotificationEntity) {`
- `FcmRepository.findAllAccountHaveFcmByUuid` — เงื่อนไข: `!listRecord.isEmpty()){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.insert` — เงื่อนไข: `rowAffected == 0){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.countNotificationByMUUID`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GlobalEventPublisher.publishSenderFcmNotification`
- `DocumentRequestService.afterCommit`
- `DocumentRequestService.afterCommit` — เงื่อนไข: `previousStoredPath != null && !previousStoredPath.trim().isEmpty()) {`; `!newKey.equals(previous.key)) {`
- `DocumentRequestService.parseStoredObjectLocation` — เงื่อนไข: `normalized.startsWith("/")) {`; `normalized.isEmpty()) {`; `key.trim().isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Invalid attachment file path.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Invalid attachment file path.")`
- `DocumentRequestService.safeDeleteObject`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_document_master_request_item` | R |
| `m_document_request` | R, U |
| `m_document_request_items` | R |
| `m_document_setting_requires` | R |
| `m_document_status` | R |
| `m_document_transaction` | C |
| `m_documents` | R |
| `m_fcm_notifications` | R |
| `m_mobile_users` | R |
| `m_send_notifications` | C, R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3, Event publisher, Notification (ขึ้นกับ branch ที่เรียก)

## 21. POST `/v1/document-request-dept-result`

ต้นทาง: [DocumentRequestController.saveDocumentDeptResult](../src/main/java/com/seaman/controller/DocumentRequestController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody DocumentDeptResultSaveRequest request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.saveDocumentDeptResult` — เงื่อนไข: `requestNo == null || requestNo.isEmpty()) {`; `availablePickupDate == null || availablePickupDate.isEmpty()) {`; `requestSummary == null) {`; `targetStatusId == null || targetStatusId.isEmpty()) {`; `updatedRows <= 0) {`; `requestId != null && !requestId.trim().isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Please provide {requestNo}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Please provide {availablePickupDate}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Document request not found.")`
- `DocumentRequestRepository.findDocumentStatusIdByThaiName`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.findLatestDepartmentResultInfo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.updateDocumentRequestStatus`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.insertDocumentTransaction`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.resolveDocumentStatusCode` — เงื่อนไข: `statusId == null) {`; `codes.isEmpty() || codes.get(0) == null || codes.get(0).trim().isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "Can not resolve document status code.")`
- `DocumentRequestService.resolveRequestSummary`
- `DocumentRequestRepository.findDocumentRequestSummaryByRequestNo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.stringValue` — เงื่อนไข: `value == null || String.valueOf(value).trim().isEmpty()) {`
- `DocumentRequestService.resolveActionedBy` — เงื่อนไข: `user != null) {`; `user.getAdminUuid() != null && !user.getAdminUuid().trim().isEmpty()) {`
- `DocumentRequestService.resolveAuthenticatedUser` — เงื่อนไข: `userObj instanceof UsersEntity) {`; `authentication == null || !authentication.isAuthenticated()) {`; `username == null || username.trim().isEmpty() || "anonymousUser".equals(username)) {`
- `UserRepository.findByUsername` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.registerNotificationAfterCommit` — เงื่อนไข: `mobileUserUuid == null || mobileUserUuid.trim().isEmpty()) {`; `!TransactionSynchronizationManager.isSynchronizationActive()`
- `SendNotificationService.sendNotification`
- `SendNotificationService.sendNotification` — เงื่อนไข: `null != fcmNotificationEntity) {`
- `FcmRepository.findAllAccountHaveFcmByUuid` — เงื่อนไข: `!listRecord.isEmpty()){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.insert` — เงื่อนไข: `rowAffected == 0){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.countNotificationByMUUID`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GlobalEventPublisher.publishSenderFcmNotification`
- `DocumentRequestService.afterCommit`
- `DocumentRequestService.afterCommit` — เงื่อนไข: `previousStoredPath != null && !previousStoredPath.trim().isEmpty()) {`; `!newKey.equals(previous.key)) {`
- `DocumentRequestService.parseStoredObjectLocation` — เงื่อนไข: `normalized.startsWith("/")) {`; `normalized.isEmpty()) {`; `key.trim().isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Invalid attachment file path.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Invalid attachment file path.")`
- `DocumentRequestService.safeDeleteObject`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_admin_users` | R |
| `m_document_request` | R, U |
| `m_document_status` | R |
| `m_document_transaction` | C, R |
| `m_documents` | R |
| `m_fcm_notifications` | R |
| `m_mobile_users` | R |
| `m_send_notifications` | C, R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3, Event publisher, Notification (ขึ้นกับ branch ที่เรียก)

## 22. POST `/v1/document-request-pickup-action`

ต้นทาง: [DocumentRequestController.saveDocumentPickupAction](../src/main/java/com/seaman/controller/DocumentRequestController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody DocumentPickupActionRequest request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.saveDocumentPickupAction` — เงื่อนไข: `requestNo == null || requestNo.isEmpty()) {`; `action == null || action.isEmpty()) {`; `requestSummary == null) {`; `note == null || note.isEmpty()) {`; `note == null || note.isEmpty()) {`; `trackingNo == null || trackingNo.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Please provide {requestNo}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Please provide {action}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Document request not found.")`
- `DocumentRequestRepository.findLatestDeliveryInfo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.findLatestDeliveryTransactionInfo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.upsertDeliveryInfoByRequestNo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.findDocumentStatusIdByThaiName`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.updateDocumentRequestStatus`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.insertDocumentTransaction`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.resolveDocumentStatusCode` — เงื่อนไข: `statusId == null) {`; `codes.isEmpty() || codes.get(0) == null || codes.get(0).trim().isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "Can not resolve document status code.")`
- `DocumentRequestService.resolveRequestSummary`
- `DocumentRequestRepository.findDocumentRequestSummaryByRequestNo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.stringValue` — เงื่อนไข: `value == null || String.valueOf(value).trim().isEmpty()) {`
- `DocumentRequestService.extractTransactionNoteValue` — เงื่อนไข: `note == null || key == null) return null;`; `value.startsWith(prefix)) {`
- `DocumentRequestService.normalizeDateValue` — เงื่อนไข: `value == null) {`
- `DocumentRequestService.resolveActionedByOrSystem` — เงื่อนไข: `actionedBy == null || actionedBy.trim().isEmpty()) {`
- `DocumentRequestService.resolveActionedBy` — เงื่อนไข: `user != null) {`; `user.getAdminUuid() != null && !user.getAdminUuid().trim().isEmpty()) {`
- `DocumentRequestService.resolveAuthenticatedUser` — เงื่อนไข: `userObj instanceof UsersEntity) {`; `authentication == null || !authentication.isAuthenticated()) {`; `username == null || username.trim().isEmpty() || "anonymousUser".equals(username)) {`
- `UserRepository.findByUsername` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.normalizeTrackingNo`
- `DocumentRequestService.registerNotificationAfterCommit` — เงื่อนไข: `mobileUserUuid == null || mobileUserUuid.trim().isEmpty()) {`; `!TransactionSynchronizationManager.isSynchronizationActive()`
- `SendNotificationService.sendNotification`
- `SendNotificationService.sendNotification` — เงื่อนไข: `null != fcmNotificationEntity) {`
- `FcmRepository.findAllAccountHaveFcmByUuid` — เงื่อนไข: `!listRecord.isEmpty()){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.insert` — เงื่อนไข: `rowAffected == 0){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.countNotificationByMUUID`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GlobalEventPublisher.publishSenderFcmNotification`
- `DocumentRequestService.afterCommit`
- `DocumentRequestService.afterCommit` — เงื่อนไข: `previousStoredPath != null && !previousStoredPath.trim().isEmpty()) {`; `!newKey.equals(previous.key)) {`
- `DocumentRequestService.parseStoredObjectLocation` — เงื่อนไข: `normalized.startsWith("/")) {`; `normalized.isEmpty()) {`; `key.trim().isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Invalid attachment file path.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Invalid attachment file path.")`
- `DocumentRequestService.safeDeleteObject`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_admin_users` | R |
| `m_delivery` | C, R |
| `m_document_request` | R, U |
| `m_document_status` | R |
| `m_document_transaction` | C, R |
| `m_documents` | R |
| `m_fcm_notifications` | R |
| `m_mobile_users` | R |
| `m_send_notifications` | C, R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3, Event publisher, Notification (ขึ้นกับ branch ที่เรียก)

## 23. POST `/v1/document-request-attachment-upload`

ต้นทาง: [DocumentRequestController.uploadDocumentRequestAttachment](../src/main/java/com/seaman/controller/DocumentRequestController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @RequestParam("requestNo") String requestNo, @RequestParam("sortOrder") Integer sortOrder, @RequestParam("file") MultipartFile file
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.uploadDocumentRequestAttachment` — เงื่อนไข: `requestNoFilter == null || requestNoFilter.isEmpty()) {`; `sortOrder == null || sortOrder <= 0) {`; `file == null || file.isEmpty()) {`; `requestSummary == null) {`; `attachmentTarget == null) {`; `affectedRows <= 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Please provide {requestNo}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Please provide valid {sortOrder}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Please provide upload {file}.")`
- `DocumentRequestRepository.findAttachmentTargetByRequestNoAndSortOrder`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.findLatestUploadedAttachmentByRequestNoAndSortOrder`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.upsertRequestItemFile`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.safeOriginalFileName` — เงื่อนไข: `fileName == null || fileName.trim().isEmpty()) {`
- `DocumentRequestService.validateAttachmentFile` — เงื่อนไข: `file.getSize() <= 0 || file.getSize() > MAX_ATTACHMENT_FILE_SIZE) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "{file} must not exceed 10 MB.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Can not read upload {file}.")`
- `DocumentRequestService.detectAttachmentMimeType` — เงื่อนไข: `!ALLOWED_ATTACHMENT_MIME_TYPES.contains(mimeType)) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "{file} supports only pdf/png/jpg/jpeg.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "{file} supports only pdf/png/jpg/jpeg.")`
- `DocumentRequestService.resolveRequestSummary`
- `DocumentRequestRepository.findDocumentRequestSummaryByRequestNo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.buildAttachmentObjectKey`
- `DocumentRequestService.uploadToObjectStorage`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Can not read upload {file}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Can not upload file to object storage: " + ex.getMessage())`
- `DocumentRequestService.registerAttachmentStorageCleanup` — เงื่อนไข: `previousStoredPath != null && !previousStoredPath.trim().isEmpty()) {`; `!newKey.equals(previous.key)) {`; `status != STATUS_COMMITTED) {`
- `DocumentRequestService.afterCommit`
- `DocumentRequestService.afterCommit` — เงื่อนไข: `previousStoredPath != null && !previousStoredPath.trim().isEmpty()) {`; `!newKey.equals(previous.key)) {`
- `DocumentRequestService.parseStoredObjectLocation` — เงื่อนไข: `normalized.startsWith("/")) {`; `normalized.isEmpty()) {`; `key.trim().isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Invalid attachment file path.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Invalid attachment file path.")`
- `DocumentRequestService.safeDeleteObject`
- `DocumentRequestService.afterCompletion` — เงื่อนไข: `status != STATUS_COMMITTED) {`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_document_master_request_item` | R |
| `m_document_request` | R |
| `m_document_request_item_files` | C, R |
| `m_document_request_items` | R |
| `m_document_setting_requires` | R |
| `m_document_status` | R |
| `m_documents` | R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3 (ขึ้นกับ branch ที่เรียก)

## 24. GET `/v1/document-request-attachment-file`

ต้นทาง: [DocumentRequestController.getDocumentRequestAttachmentFile](../src/main/java/com/seaman/controller/DocumentRequestController.java)

**Input / signature**

```java
@RequestParam("requestNo") String requestNo, @RequestParam("sortOrder") Integer sortOrder, @RequestParam(value = "download", required = false, defaultValue = "false") boolean download
```

**Business logic และการเรียกต่อ**

- `DocumentRequestService.getDocumentRequestAttachmentFile` — เงื่อนไข: `requestNoFilter == null || requestNoFilter.isEmpty()) {`; `sortOrder == null || sortOrder <= 0) {`; `attachment == null) {`; `filePath == null || filePath.trim().isEmpty()) {`; `metadata != null && metadata.getContentType() != null && !metadata.getContentType().trim().isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Please provide {requestNo}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Please provide valid {sortOrder}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Attachment file not found.")`
- `DocumentRequestRepository.findLatestUploadedAttachmentByRequestNoAndSortOrder`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestService.parseStoredObjectLocation` — เงื่อนไข: `normalized.startsWith("/")) {`; `normalized.isEmpty()) {`; `key.trim().isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Invalid attachment file path.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Invalid attachment file path.")`
- `DocumentRequestService.extractFileName` — เงื่อนไข: `objectKey == null || objectKey.trim().isEmpty()) {`; `slashIndex == -1 || slashIndex == normalized.length() - 1) {`
- `DocumentRequestService.inferContentType` — เงื่อนไข: `"pdf".equals(extension)) {`; `"png".equals(extension)) {`; `"jpg".equals(extension) || "jpeg".equals(extension)) {`
- `DocumentRequestService.extractExtension` — เงื่อนไข: `filename == null || filename.isEmpty() || !filename.contains(".")) {`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_document_request` | R |
| `m_document_request_item_files` | R |
| `m_document_request_items` | R |
| `m_document_setting_requires` | R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3 (ขึ้นกับ branch ที่เรียก)

## 25. GET `/.well-known/assetlinks.json`

ต้นทาง: [AppActivateController.getRadarData](../src/main/java/com/seaman/controller/AppActivateController.java)

**Input / signature**

```java
(ไม่มี parameter)
```

**Business logic และการเรียกต่อ**

- ไม่พบการเรียก service method ที่ไล่ต่อได้; ตรวจ controller ต้นทางสำหรับ response โดยตรง

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 26. POST `/v1/list-form`

ต้นทาง: [DocumentController.login](../src/main/java/com/seaman/controller/DocumentController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody FormRq formRq
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentService.getAllForm` — เงื่อนไข: `startNum < 0){`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL," {size} can not more than {lastNum}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRepository.listAllForm`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRepository.getTotalForm`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_forms` | R |

## 27. POST `/v1/form/add`

ต้นทาง: [DocumentController.createCourse](../src/main/java/com/seaman/controller/DocumentController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody FormRq request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentService.insertForm` — เงื่อนไข: `!documentRepository.listFormByFormFileName(request.getFormFileName())){`; `documentRepository.insertForm(entity)) {`; `!"".equals(request.getFormFile()) || null != request.getFormFile()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL," Form file name already exist. ")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRepository.listFormByFormFileName` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRepository.insertForm` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRepository.getMaxId`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_forms` | R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3 (ขึ้นกับ branch ที่เรียก)

## 28. POST `/v1/form/update`

ต้นทาง: [DocumentController.updateCourse](../src/main/java/com/seaman/controller/DocumentController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody FormRq request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentService.updateCourse` — เงื่อนไข: `!documentRepository.listFormByFormFileName(request.getFormFileName())){`; `documentRepository.updateForm(request,username)) {`; `!"".equals(request.getFormFile()) || null != request.getFormFile()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL," Form file name already exist. ")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRepository.listFormByFormFileName` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRepository.updateForm` — เงื่อนไข: `form.getFormName()!=null){`; `form.getFormFileName()!=null){`; `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "{formId} does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_forms` | R, U |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3 (ขึ้นกับ branch ที่เรียก)

## 29. POST `/v1/form/delete`

ต้นทาง: [DocumentController.deleteCourse](../src/main/java/com/seaman/controller/DocumentController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody FormRq request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentService.deleteForm` — เงื่อนไข: `documentRepository.listFormById(formId.toString())!=null){`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRepository.listFormById` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "{formId} does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRepository.deleteForm` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_forms` | D, R |

## 30. GET `/v1/list-form/{id}`

ต้นทาง: [DocumentController.listFormById](../src/main/java/com/seaman/controller/DocumentController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @PathVariable String id
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentService.getFormById`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRepository.listFormById` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "{formId} does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_forms` | R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3 (ขึ้นกับ branch ที่เรียก)

## 31. GET `/v1/from-download`

ต้นทาง: [DocumentController.getImage](../src/main/java/com/seaman/controller/DocumentController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @RequestParam("formId") String formId
```

**Business logic และการเรียกต่อ**

- `DocumentService.downloadForm`
- `DocumentRepository.listFormById` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "{formId} does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_forms` | R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3 (ขึ้นกับ branch ที่เรียก)

## 32. POST `/v1/list-news`

ต้นทาง: [NewsController.listNews](../src/main/java/com/seaman/controller/NewsController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody NewsRq newsRq
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `NewsService.getAllNews` — เงื่อนไข: `startNum < 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, " {size} can not more than {lastNum}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `NewsRepository.getTotalRecord`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `NewsRepository.listAllNews` — เงื่อนไข: `request.getNewsType() != null & request.getNewsTitle() != null) {`; `request.getNewsType() != null & request.getNewsTitle() == null) {`; `request.getNewsType() == null & request.getNewsTitle() != null) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `NewsRepository.listAllNewsCount` — เงื่อนไข: `request.getNewsType() != null & request.getNewsTitle() != null) {`; `request.getNewsType() != null & request.getNewsTitle() == null) {`; `request.getNewsType() == null & request.getNewsTitle() != null) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_news` | R |

## 33. POST `/v1/news/add`

ต้นทาง: [NewsController.createNews](../src/main/java/com/seaman/controller/NewsController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody NewsRq newsRq
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `NewsService.insertNews` — เงื่อนไข: `!"".equals(request.getNewsPictureFileName()) && null != request.getNewsPictureFileName()) {`; `!"".equals(request.getNewsPictureFromFile()) || null != request.getNewsPictureFromFile()) {`; `newsId != 0) {`; `request.getNewsStatus().equals("A")) {`; `request.getNewsType().equals("SHIP")) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `FrameworkUtils.generateUUID`
- `NewsRepository.insertNews` — เงื่อนไข: `rowAffected == 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `NewsRepository.getMaxId`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationService.senderFcmNews`
- `FcmRepository.findAllAccountHaveFCM`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.insert` — เงื่อนไข: `rowAffected == 0){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.countNotificationByMUUID`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GlobalEventPublisher.publishSenderFcmNotification`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_fcm_notifications` | R |
| `m_mobile_users` | R |
| `m_news` | R |
| `m_send_notifications` | C, R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3, Event publisher, Notification (ขึ้นกับ branch ที่เรียก)

## 34. POST `/v1/news/add/manual`

ต้นทาง: [NewsController.createNewsManual](../src/main/java/com/seaman/controller/NewsController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody NewsRq newsRq
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `NewsService.insertNewsManual` — เงื่อนไข: `!"".equals(request.getNewsPictureFileName()) && null != request.getNewsPictureFileName()) {`; `!"".equals(request.getNewsPictureFromFile()) || null != request.getNewsPictureFromFile()) {`; `newsId != 0) {`; `request.getNewsStatus().equals("A")) {`; `request.getNewsType().equals("SHIP")) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `FrameworkUtils.generateUUID`
- `NewsRepository.insertNews` — เงื่อนไข: `rowAffected == 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `NewsRepository.getMaxId`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationService.senderFcmNewsManual`
- `SendNotificationRepository.insert` — เงื่อนไข: `rowAffected == 0){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.countNotificationByMUUID`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GlobalEventPublisher.publishSenderFcmNotification`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_news` | R |
| `m_send_notifications` | C, R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3, Event publisher, Notification (ขึ้นกับ branch ที่เรียก)

## 35. POST `/v1/news/update`

ต้นทาง: [NewsController.updateCourse](../src/main/java/com/seaman/controller/NewsController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody NewsRq request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `NewsService.updateNews` — เงื่อนไข: `!"".equals(request.getNewsPictureFileName()) && null != request.getNewsPictureFileName()) {`; `newsRepository.updateNews(request, username)) {`; `!"".equals(request.getNewsPictureFromFile()) || null != request.getNewsPictureFromFile()) {`; `request.getNewsStatus().equals("A")) {`; `request.getNewsType().equals("SHIP")) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `FrameworkUtils.generateUUID`
- `NewsRepository.updateNews` — เงื่อนไข: `request.getNewsDetails() != null) {`; `request.getNewsPictureFileName() != null) {`; `request.getNewsTitle() != null) {`; `request.getNewsType() != null) {`; `request.getNewsStatus() != null) {`; `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "{newsId} does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationService.senderFcmNews`
- `FcmRepository.findAllAccountHaveFCM`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.insert` — เงื่อนไข: `rowAffected == 0){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.countNotificationByMUUID`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GlobalEventPublisher.publishSenderFcmNotification`
- `SendNotificationRepository.deleteNotiWhenNotFound` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_fcm_notifications` | R |
| `m_mobile_users` | R |
| `m_news` | U |
| `m_send_notifications` | C, D, R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3, Event publisher, Notification (ขึ้นกับ branch ที่เรียก)

## 36. POST `/v1/news/delete`

ต้นทาง: [NewsController.deleteCourse](../src/main/java/com/seaman/controller/NewsController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody NewsRq request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `NewsService.deleteNews` — เงื่อนไข: `entity != null) {`; `isStatus) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `NewsRepository.listById` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "{newsId} does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `NewsRepository.deleteNews` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.deleteNotiWhenNotFound` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_news` | D, R |
| `m_send_notifications` | D |

**ผลข้างเคียง/ระบบภายนอก:** Notification (ขึ้นกับ branch ที่เรียก)

## 37. GET `/v1/list-news/{id}`

ต้นทาง: [NewsController.listFormById](../src/main/java/com/seaman/controller/NewsController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @PathVariable String id
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `NewsService.getNewsById`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `NewsRepository.listById` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "{newsId} does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_news` | R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3 (ขึ้นกับ branch ที่เรียก)

## 38. POST `/v1/send-noti/news`

ต้นทาง: [NewsController.sendNotiNews](../src/main/java/com/seaman/controller/NewsController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @RequestBody SendNotificationReq req
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationService.sendNotificationManual`
- `SendNotificationRepository.insert` — เงื่อนไข: `rowAffected == 0){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.countNotificationByMUUID`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GlobalEventPublisher.publishSenderFcmNotification`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_send_notifications` | C, R |

**ผลข้างเคียง/ระบบภายนอก:** Event publisher, Notification (ขึ้นกับ branch ที่เรียก)

## 39. GET `/v1/news/preview/{id}`

ต้นทาง: [NewsController.previewNews](../src/main/java/com/seaman/controller/NewsController.java)

**Input / signature**

```java
@PathVariable String id
```

**Business logic และการเรียกต่อ**

- `NewsService.previewNews`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `NewsRepository.listById` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "{newsId} does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_news` | R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3 (ขึ้นกับ branch ที่เรียก)

## 40. POST `/v1/login`

ต้นทาง: [AuthController.login](../src/main/java/com/seaman/controller/AuthController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody LoginRequest loginRequest
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AuthService.login` — เงื่อนไข: `usersEntityOptional.isEmpty()) {`; `!this.matchPassword(loginRequest.getPassword(), usersEntity.getPassword())) {`; `!"A".equals(usersEntity.getUserStatus())) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_USERNAME_PASSWORD_INCORRECT, "")`
  - Error: `BusinessException(AppStatus.EXCEPTION_USERNAME_PASSWORD_INCORRECT, "")`
  - Error: `BusinessException(AppStatus.DATA_NOT_FOUND, "")`
- `UserRepository.findByUsername` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `FrameworkUtils.generateUUID`
- `JwtTokenService.generateToken`
- `JwtTokenService.doGenerateToken`
- `JwtTokenService.generateToken`
- `JwtTokenService.generateToken`
- `SessionRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserRepository.updateLastLogin` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DateUtil.convertTime`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_admin_users` | U |

## 41. POST `/v1/register`

ต้นทาง: [AuthController.register](../src/main/java/com/seaman/controller/AuthController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody RegisterRequest request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AuthService.register` — เงื่อนไข: `isEmail.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EMAIL_IS_EXISTING, "")`
- `FrameworkUtils.generateUUID`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserRepository.findByEmail` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `FrameworkUtils.toObjectToJson`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 42. GET `/v1/profile`

ต้นทาง: [AuthController.profile](../src/main/java/com/seaman/controller/AuthController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `AuthService.getUserAdminProfile`
- `CompanyRepository.findByCode` — เงื่อนไข: `!listAll.isEmpty()){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `PositionRepository.findByCode` — เงื่อนไข: `!listAll.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupRepository.findById` — เงื่อนไข: `!listAll.isEmpty()){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_companys` | R |
| `m_groups` | R |
| `m_positions` | R |

## 43. GET `/v1/master`

ต้นทาง: [MasterController.master](../src/main/java/com/seaman/controller/MasterController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `MasterDataService.list`
- `CompanyRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `PositionRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 44. GET `/v1/master/schools`

ต้นทาง: [MasterController.masterSchools](../src/main/java/com/seaman/controller/MasterController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `MasterDataService.listSchools`
- `JwtTokenService.getUsernameFromToken`
- `JwtTokenService.getClaimFromToken`
- `JwtTokenService.getAllClaimsFromToken`
- `CompanyRepository.getCompanyCode` — เงื่อนไข: `listAll != null && !listAll.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SchoolRepository.findAll` — เงื่อนไข: `companyType.equals("Training School")){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 45. GET `/v1/master/companys`

ต้นทาง: [MasterController.masterCompanys](../src/main/java/com/seaman/controller/MasterController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `MasterDataService.listCompanys`
- `JwtTokenService.getUsernameFromToken`
- `JwtTokenService.getClaimFromToken`
- `JwtTokenService.getAllClaimsFromToken`
- `CompanyRepository.getCompanyCode` — เงื่อนไข: `listAll != null && !listAll.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SchoolRepository.findAll` — เงื่อนไข: `companyType.equals("Training School")){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 46. GET `/v1/master/course-name`

ต้นทาง: [MasterController.masterCourse](../src/main/java/com/seaman/controller/MasterController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `MasterDataService.getCourseName`
- `DocumentRepository.listCourseName`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_course_name` | R |

## 47. GET `/v1/master/group-name`

ต้นทาง: [MasterController.masterGroup](../src/main/java/com/seaman/controller/MasterController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `MasterDataService.getGroupName`
- `GroupRepository.listGroupName`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 48. GET `/v1/master/menu`

ต้นทาง: [MasterController.masterMenu](../src/main/java/com/seaman/controller/MasterController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `MasterDataService.getMenuName`
- `MenuRepository.getMenuName`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_menus` | R |

## 49. GET `/v1/master/documents`

ต้นทาง: [MasterController.masterDocumentsName](../src/main/java/com/seaman/controller/MasterController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `MasterDataService.masterDataDocuments`
- `DocumentRepository.findByType` — เงื่อนไข: `!"ALL".equals(docType)){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_documents` | R |

## 50. GET `/v1/master/company`

ต้นทาง: [MasterController.masterCompany](../src/main/java/com/seaman/controller/MasterController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `MasterDataService.masterCompany`
- `CompanyRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 51. POST `/v1/list-menu`

ต้นทาง: [MenuController.login](../src/main/java/com/seaman/controller/MenuController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody MenuRequest menuRequest
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `MenuService.menuList` — เงื่อนไข: `menuEntityOptional.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_USERNAME_PASSWORD_INCORRECT, "")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserRepository.getAllGroupByUsername` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `MenuRepository.findByUsername` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `MenuRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 52. POST `/v1/get-authorised`

ต้นทาง: [MenuController.getAuthorised](../src/main/java/com/seaman/controller/MenuController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody MenuAuthorizedRequest menuAuthorizedRequest
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `MenuService.getAuthorised` — เงื่อนไข: `menuEntityOptional.isEmpty()) {`; `menuPermissionEntities.isEmpty()) {`; `PermissionCode.CREATE.equals(item.getPermissionCode())) {`; `PermissionCode.EDIT.equals(item.getPermissionCode())) {`; `PermissionCode.DELETE.equals(item.getPermissionCode())) {`; `PermissionCode.DOWNLOAD.equals(item.getPermissionCode())) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_USERNAME_PASSWORD_INCORRECT, "")`
  - Error: `BusinessException(AppStatus.PERMISSION_DENINED, descriptionFail, null)`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `MenuRepository.listAuthorized`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 53. POST `/v1/user-mobile/list`

ต้นทาง: [CertificationController.listNews](../src/main/java/com/seaman/controller/CertificationController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody UserMobileRequest request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileService.listUserMobile` — เงื่อนไข: `startNum < 0){`; `null  != companyEntity && "Shipping Company".equals(companyEntity.getCompanyType())){`; `"Training School".equals(companyEntity.getCompanyType()) || "App Owner".equals(companyEntity.getCompanyType())){`; `null == request.getFirstName()) {`; `null == request.getLastName()){`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL," {size} can not more than {lastNum}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CompanyRepository.getCompanyCode` — เงื่อนไข: `listAll != null && !listAll.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileRepository.findUserMobileAll` — เงื่อนไข: `"".equals(request.getFirstName()) && "".equals(request.getLastName())  && "".equals(request.getSmartSeamanId())) {`; `isSelectNull) {`; `!"".equals(request.getSmartSeamanId()) && null != request.getSmartSeamanId()) {`; `!"".equals(request.getFirstName())) {`; `!"".equals(request.getLastName()) ) {`; `!"".equals(request.getSmartSeamanId()) && null != request.getSmartSeamanId()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileRepository.findUserMobileAllCount` — เงื่อนไข: `"".equals(request.getFirstName()) && "".equals(request.getLastName())  && "".equals(request.getSmartSeamanId())) {`; `isSelectNull) {`; `!"".equals(request.getSmartSeamanId()) && null != request.getSmartSeamanId()) {`; `!"".equals(request.getFirstName())) {`; `!"".equals(request.getLastName()) ) {`; `!"".equals(request.getSmartSeamanId()) && null != request.getSmartSeamanId()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_companys` | R |
| `m_mobile_users` | R |
| `m_positions` | R |

## 54. POST `/v1/cert-type-cot`

ต้นทาง: [CertificationController.documentListCot](../src/main/java/com/seaman/controller/CertificationController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody CertificationRequest request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CertificationService.listCot` — เงื่อนไข: `startNum < 0){`; `null == entity.getCertStartDate() && null == entity.getCertEndDate()) {`; `null != entity.getCertEndDate()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL," {size} can not more than {lastNum}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CertificationRepository.getTotalRecord`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CertificationRepository.listCertByTypeMobileUuid`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DateUtil.formatDateToString` — เงื่อนไข: `date != null && StringUtils.isNotEmpty(pattern)) {`
- `DateUtil.calculateDisplayDateCertRemain`
- `DateUtil.convertStringToDate` — เงื่อนไข: `dateStr == null) {`
- `DateUtil.dateToCalendar`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_certificates` | R |
| `m_documents` | R |

## 55. POST `/v1/cert-type-document`

ต้นทาง: [CertificationController.documentListDocument](../src/main/java/com/seaman/controller/CertificationController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody CertificationRequest request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CertificationService.listCot` — เงื่อนไข: `startNum < 0){`; `null == entity.getCertStartDate() && null == entity.getCertEndDate()) {`; `null != entity.getCertEndDate()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL," {size} can not more than {lastNum}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CertificationRepository.getTotalRecord`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CertificationRepository.listCertByTypeMobileUuid`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DateUtil.formatDateToString` — เงื่อนไข: `date != null && StringUtils.isNotEmpty(pattern)) {`
- `DateUtil.calculateDisplayDateCertRemain`
- `DateUtil.convertStringToDate` — เงื่อนไข: `dateStr == null) {`
- `DateUtil.dateToCalendar`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_certificates` | R |
| `m_documents` | R |

## 56. GET `/v1/cert-user-preview`

ต้นทาง: [CertificationController.getImage](../src/main/java/com/seaman/controller/CertificationController.java)

**Input / signature**

```java
@RequestParam("certCode") String certCode, @RequestParam("mobileUserUuid") String mobileUserUuid
```

**Business logic และการเรียกต่อ**

- `CertificationService.veiwCertImage` — เงื่อนไข: `null == certificateEntity){`
  - Error: `BusinessException(AppStatus.DATA_NOT_FOUND, certCode)`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `CertificationRepository.findByMobileUserUuid` — เงื่อนไข: `!listAll.isEmpty()){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_certificates` | R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3 (ขึ้นกับ branch ที่เรียก)

## 57. POST `/v1/documents/certification/create`

ต้นทาง: [CertificationController.documentCreate](../src/main/java/com/seaman/controller/CertificationController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody DocumentCreateRequest request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CertificationService.documentCreate` — เงื่อนไข: `!certificateEntityList.isEmpty()) {`; `certificationRepository.insert(entity)) {`; `!"".equals(request.getFileCert()) || null != request.getFileCert()) {`
  - Error: `BusinessException(AppStatus.DATA_ALREADY, request.getDocumentCode())`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `FrameworkUtils.generateUUID`
- `CertificationRepository.findByUsersAndCertCodeList`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CertificationRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DateUtil.convertStringToDate` — เงื่อนไข: `dateStr == null) {`
- `SendNotificationService.sendNotification`
- `SendNotificationService.sendNotification` — เงื่อนไข: `null != fcmNotificationEntity) {`
- `FcmRepository.findAllAccountHaveFcmByUuid` — เงื่อนไข: `!listRecord.isEmpty()){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.insert` — เงื่อนไข: `rowAffected == 0){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.countNotificationByMUUID`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GlobalEventPublisher.publishSenderFcmNotification`
- `FrameworkUtils.toObjectToJson`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_certificates` | C, R |
| `m_fcm_notifications` | R |
| `m_mobile_users` | R |
| `m_send_notifications` | C, R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3, Event publisher, Notification (ขึ้นกับ branch ที่เรียก)

## 58. POST `/v1/documents/certification/update`

ต้นทาง: [CertificationController.documentUpdate](../src/main/java/com/seaman/controller/CertificationController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody DocumentUpdateRequest request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CertificationService.documentUpdate` — เงื่อนไข: `certificateEntityList.isEmpty()) {`; `request.getIsChangeFile().equals("N")){`; `isStatusUpdate) {`; `isStatusUpdate) {`
  - Error: `BusinessException(AppStatus.DATA_EXITING, request.getDocumentCode())`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `FrameworkUtils.generateUUID`
- `CertificationRepository.findByUsersAndCertCodeList`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CertificationRepository.updateNoChangeFile` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CertificationRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationService.sendNotification`
- `SendNotificationService.sendNotification` — เงื่อนไข: `null != fcmNotificationEntity) {`
- `FcmRepository.findAllAccountHaveFcmByUuid` — เงื่อนไข: `!listRecord.isEmpty()){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.insert` — เงื่อนไข: `rowAffected == 0){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.countNotificationByMUUID`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GlobalEventPublisher.publishSenderFcmNotification`
- `FrameworkUtils.toObjectToJson`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_certificates` | R, U |
| `m_fcm_notifications` | R |
| `m_mobile_users` | R |
| `m_send_notifications` | C, R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3, Event publisher, Notification (ขึ้นกับ branch ที่เรียก)

## 59. DELETE `/v1/documents/certification/delete`

ต้นทาง: [CertificationController.documentDelete](../src/main/java/com/seaman/controller/CertificationController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @RequestParam("certCode") String certCode, @RequestParam("uUid") String uUid
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CertificationService.documentDelete` — เงื่อนไข: `certificateEntityList.isEmpty()) {`; `certificationRepository.documentDelete(userMobileUuid, certCode)) {`
  - Error: `BusinessException(AppStatus.DATA_EXITING, certCode)`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CertificationRepository.findByUsersAndCertCodeList`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CertificationRepository.documentDelete` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationService.sendNotification`
- `SendNotificationService.sendNotification` — เงื่อนไข: `null != fcmNotificationEntity) {`
- `FcmRepository.findAllAccountHaveFcmByUuid` — เงื่อนไข: `!listRecord.isEmpty()){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.insert` — เงื่อนไข: `rowAffected == 0){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.countNotificationByMUUID`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GlobalEventPublisher.publishSenderFcmNotification`
- `FrameworkUtils.toObjectToJson`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_certificates` | D, R |
| `m_fcm_notifications` | R |
| `m_mobile_users` | R |
| `m_send_notifications` | C, R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3, Event publisher, Notification (ขึ้นกับ branch ที่เรียก)

## 60. GET `/v1/documents/certification/edit`

ต้นทาง: [CertificationController.documentEdit](../src/main/java/com/seaman/controller/CertificationController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @RequestParam("certCode") String certCode, @RequestParam("uUid") String uUid
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CertificationService.documentEdit` — เงื่อนไข: `certificateEntityList.isEmpty()) {`; `null == item.getCertEndDate()) {`; `null != item.getCertFile() && !"".equals(item.getCertFile())) {`
  - Error: `BusinessException(AppStatus.DATA_EXITING, certCode)`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CertificationRepository.findByUsersAndCertCodeListForEdit`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DateUtil.convertStringToDate` — เงื่อนไข: `dateStr == null) {`
- `FrameworkUtils.toObjectToJson`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_certificates` | R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3 (ขึ้นกับ branch ที่เรียก)

## 61. GET `/`

ต้นทาง: [HomeController.index](../src/main/java/com/seaman/controller/HomeController.java)

**Input / signature**

```java
(ไม่มี parameter)
```

**Business logic และการเรียกต่อ**

- ไม่พบการเรียก service method ที่ไล่ต่อได้; ตรวจ controller ต้นทางสำหรับ response โดยตรง

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 62. GET `/health`

ต้นทาง: [HomeController.health](../src/main/java/com/seaman/controller/HomeController.java)

**Input / signature**

```java
(ไม่มี parameter)
```

**Business logic และการเรียกต่อ**

- ไม่พบการเรียก service method ที่ไล่ต่อได้; ตรวจ controller ต้นทางสำหรับ response โดยตรง

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 63. GET `/v1/user-mobile/profile`

ต้นทาง: [UserMobileProfileController.profile](../src/main/java/com/seaman/controller/UserMobileProfileController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @RequestParam("mobileUUID") String mobileUUID
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `ProfileService.getProfile` — เงื่อนไข: `null != userMobileEntity.getDateOfBirth() && !"".equals(userMobileEntity.getDateOfBirth())) {`; `null != userMobileEntity.getMobileNumber()){`; `null != userMobileEntity.getEmail()){`; `null != userMobileEntity.getCompanyCode()){`; `null != userMobileEntity.getPositionCode()){`
- `UserMobileRepository.findUserMobileByUUID` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DateUtil.parseStringToDate` — เงื่อนไข: `StringUtils.isNotEmpty(dateString) && StringUtils.isNotEmpty(pattern)) {`
- `DateUtil.formatDateToString` — เงื่อนไข: `date != null && StringUtils.isNotEmpty(pattern)) {`
- `DateUtil.calculateDisplayAge`
- `DateUtil.convertStringToDate` — เงื่อนไข: `dateStr == null) {`
- `DateUtil.dateToCalendar`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_companys` | R |
| `m_mobile_users` | R |
| `m_positions` | R |

## 64. GET `/v1/user-mobile/profile/image`

ต้นทาง: [UserMobileProfileController.getImage](../src/main/java/com/seaman/controller/UserMobileProfileController.java)

**Input / signature**

```java
@RequestParam("mobileUUID") String mobileUUID
```

**Business logic และการเรียกต่อ**

- `ProfileService.getProfileImage`
- `UserMobileRepository.findUserMobileByUUID` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_companys` | R |
| `m_mobile_users` | R |
| `m_positions` | R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3 (ขึ้นกับ branch ที่เรียก)

## 65. GET `/v1/get-all-user`

ต้นทาง: [UserMobileProfileController.countAllUser](../src/main/java/com/seaman/controller/UserMobileProfileController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileService.getCountAllUser` — เงื่อนไข: `companyType.equals("Shipping Company")){`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `CompanyRepository.getCompanyType`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CompanyRepository.getCompanyCode` — เงื่อนไข: `listAll != null && !listAll.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileRepository.countAllUserByCompanyCode`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileRepository.countAllUser`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 66. GET `/v1/get-less-three`

ต้นทาง: [UserMobileProfileController.getLessThanThree](../src/main/java/com/seaman/controller/UserMobileProfileController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileService.getLessThanThree` — เงื่อนไข: `companyType.equals("Shipping Company")){`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `CompanyRepository.getCompanyType`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CompanyRepository.getCompanyCode` — เงื่อนไข: `listAll != null && !listAll.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileRepository.getLessThanThreeMonthByCompanyCode` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileRepository.getLessThanThreeMonth` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 67. GET `/v1/get-less-six`

ต้นทาง: [UserMobileProfileController.getLessThanSix](../src/main/java/com/seaman/controller/UserMobileProfileController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileService.getLessThanSix` — เงื่อนไข: `companyType.equals("Shipping Company")){`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `CompanyRepository.getCompanyType`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CompanyRepository.getCompanyCode` — เงื่อนไข: `listAll != null && !listAll.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileRepository.getLessThanSixMonthByCompanyCode` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileRepository.getLessThanSixMonth` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 68. GET `/v1/get-less-year`

ต้นทาง: [UserMobileProfileController.getLessThanYear](../src/main/java/com/seaman/controller/UserMobileProfileController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileService.getLessThanYear` — เงื่อนไข: `companyType.equals("Shipping Company")){`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `CompanyRepository.getCompanyType`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CompanyRepository.getCompanyCode` — เงื่อนไข: `listAll != null && !listAll.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileRepository.getLessThanYearByCompanyCode` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileRepository.getLessThanYear` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 69. POST `/v1/list-mobile-user/{id}`

ต้นทาง: [UserMobileProfileController.listCourseById](../src/main/java/com/seaman/controller/UserMobileProfileController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @PathVariable String id, @RequestBody DashboardRequest request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileService.listUserMobileSummary` — เงื่อนไข: `startNum < 0) {`; `companyType.equals("Shipping Company")){`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, " {size} can not more than {lastNum}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `CompanyRepository.getCompanyType`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `CompanyRepository.getCompanyCode` — เงื่อนไข: `listAll != null && !listAll.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileRepository.listMobileUser` — เงื่อนไข: `month.equals("3")) {`; `month.equals("6")) {`; `month.equals("12")) {`; `companyCode != null) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileRepository.mobileUserCount` — เงื่อนไข: `month.equals("3")) {`; `month.equals("6")) {`; `month.equals("12")) {`; `companyCode != null) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 70. GET `/v1/smartseaman-code-list`

ต้นทาง: [UserMobileProfileController.listSmartSeaman](../src/main/java/com/seaman/controller/UserMobileProfileController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @RequestParam(value = "search", required = false) String search
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileService.searchSmartSeamanCode`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `UserMobileRepository.listSmartSeamanCode` — เงื่อนไข: `search != null) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_mobile_users` | R |

## 71. GET `/v1/document-renewals/{requestNo}`

ต้นทาง: [DocumentRenewalController.detail](../src/main/java/com/seaman/controller/DocumentRenewalController.java)

**Input / signature**

```java
HttpServletRequest request, @PathVariable String requestNo
```

**Business logic และการเรียกต่อ**

- `DocumentRenewalDetailService.detail` — เงื่อนไข: `row == null) {`; `DEPT_SUBMISSION_STATUSES.contains(statusCode)) {`; `deptRow != null) response.setDeptSubmission(mapDeptSubmission(deptRow));`; `DELIVERY_STATUSES.contains(statusCode)) {`; `deliveryRow != null) response.setDelivery(mapDelivery(deliveryRow, deliveryTransaction));`
  - Error: `BusinessException(AppStatus.DATA_NOT_FOUND, "Request not found: " + requestNo)`
- `DocumentRenewalRepository.findByRequestNo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRenewalRepository.findItemsByRequestId`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRenewalRepository.findFilesByRequestId`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `ProfileService.getProfile` — เงื่อนไข: `null != userMobileEntity.getDateOfBirth() && !"".equals(userMobileEntity.getDateOfBirth())) {`; `null != userMobileEntity.getMobileNumber()){`; `null != userMobileEntity.getEmail()){`; `null != userMobileEntity.getCompanyCode()){`; `null != userMobileEntity.getPositionCode()){`
- `UserMobileRepository.findUserMobileByUUID` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DateUtil.parseStringToDate` — เงื่อนไข: `StringUtils.isNotEmpty(dateString) && StringUtils.isNotEmpty(pattern)) {`
- `DateUtil.formatDateToString` — เงื่อนไข: `date != null && StringUtils.isNotEmpty(pattern)) {`
- `DateUtil.calculateDisplayAge`
- `DateUtil.convertStringToDate` — เงื่อนไข: `dateStr == null) {`
- `DateUtil.dateToCalendar`
- `DocumentRequestRepository.ensureDeliveryAddress` — เงื่อนไข: `deliveryAddress != null) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.findDeliveryAddress` — เงื่อนไข: `deliveryAddressList.isEmpty()) {`
- `DocumentRequestRepository.insertDeliveryAddress` — เงื่อนไข: `insertedRows > 0) {`
- `DocumentRequestRepository.findLatestDepartmentSubmissionInfo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRenewalRepository.findDeliveryByRequestId`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.findLatestDeliveryTransactionInfo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRenewalDetailService.str`
- `DocumentRenewalDetailService.formatDatetime` — เงื่อนไข: `value == null) return null;`; `value instanceof LocalDateTime) {`; `value instanceof java.sql.Timestamp) {`; `value instanceof java.util.Date) {`
- `DocumentRenewalDetailService.toBoolean` — เงื่อนไข: `value == null) return false;`; `value instanceof Boolean) return (Boolean) value;`; `value instanceof Number) return ((Number) value).intValue() != 0;`
- `DocumentRenewalDetailService.mapItem`
- `DocumentRenewalDetailService.toInt` — เงื่อนไข: `value == null) return null;`; `value instanceof Number) return ((Number) value).intValue();`
- `DocumentRenewalDetailService.mapDeptSubmission`
- `DocumentRenewalDetailService.buildDeptResult` — เงื่อนไข: `resultInfo == null && receivedInfo == null) {`; `resultInfo != null) {`; `receivedInfo != null) {`
- `DocumentRequestRepository.findLatestDepartmentResultInfo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.findLatestDepartmentReceiveInfo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRenewalDetailService.mapDelivery` — เงื่อนไข: `shippedDateValue == null) {`
- `DocumentRenewalDetailService.extractNoteValue` — เงื่อนไข: `note == null || key == null) return null;`; `value.startsWith(prefix)) {`
- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `districts` | R |
| `m_admin_users` | R |
| `m_companys` | R |
| `m_delivery` | R |
| `m_delivery_address` | C, R |
| `m_document_master_request_item` | R |
| `m_document_request` | R |
| `m_document_request_item_files` | R |
| `m_document_request_items` | R |
| `m_document_setting_requires` | R |
| `m_document_status` | R |
| `m_document_transaction` | R |
| `m_documents` | R |
| `m_mobile_users` | R |
| `m_positions` | R |
| `provinces` | R |
| `subdistricts` | R |

## 72. GET `/v1/document-renewals/{requestNo}/tracking`

ต้นทาง: [DocumentRenewalController.tracking](../src/main/java/com/seaman/controller/DocumentRenewalController.java)

**Input / signature**

```java
HttpServletRequest request, @PathVariable String requestNo
```

**Business logic และการเรียกต่อ**

- `DocumentRenewalDetailService.tracking` — เงื่อนไข: `row == null) {`; `!DELIVERY_STATUSES.contains(statusCode)) {`; `trackingNo == null || trackingNo.trim().isEmpty()) {`; `!"DELIVERED".equals(statusCode)) {`
  - Error: `BusinessException(AppStatus.DATA_NOT_FOUND, "Request not found: " + requestNo)`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Tracking is not available for this request status.")`
  - Error: `BusinessException(AppStatus.DATA_NOT_FOUND, "Tracking number not found.")`
- `DocumentRenewalRepository.findByRequestNo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRenewalRepository.findDeliveryByRequestId`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `ThailandPostTrackingService.track`
- `ThailandPostTrackingService.track` — เงื่อนไข: `trackingNos == null || trackingNos.isEmpty()) {`; `trackingNos.size() > 100) {`
  - Error: `IllegalArgumentException("Thailand Post accepts up to 100 tracking numbers per request.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Thailand Post tracking service is unavailable.")`
- `ThailandPostTrackingService.requestTracking`
- `ThailandPostTrackingService.getApiUrl` — เงื่อนไข: `configuredApiUrl == null || configuredApiUrl.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Thailand Post API URL is not configured.")`
- `ThailandPostTrackingService.normalizeConfigValue` — เงื่อนไข: `value == null) {`; `normalized.length() >= 2) {`; `(first == '"' && last == '"') || (first == '\'' && last == '\'')) {`
- `ThailandPostTrackingService.map`
- `ThailandPostTrackingService.getAccessToken` — เงื่อนไข: `accessToken != null && Instant.now().isBefore(accessTokenExpiresAt)) {`; `configuredTokenKey == null || configuredTokenKey.trim().isEmpty()) {`; `configuredTokenKey == null || configuredTokenKey.trim().isEmpty()) {`; `token == null || String.valueOf(token).trim().isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Thailand Post token key is not configured.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, "Thailand Post authentication failed.")`
- `ThailandPostTrackingService.saveCachedAccessToken`
- `ThailandPostTrackingService.normalize` — เงื่อนไข: `rawEvents instanceof List) {`; `event == null) {`
- `ThailandPostTrackingService.value`
- `DocumentRenewalDetailService.str`
- `DocumentRenewalDetailService.markDeliveredIfSuccessful` — เงื่อนไข: `!hasSuccessfulDelivery(trackingResult)) {`; `deliveredStatusId == null) {`; `updatedRows == 0) {`; `mobileUserUuid == null || mobileUserUuid.trim().isEmpty()) {`; `trackingNo != null && !trackingNo.trim().isEmpty()) {`
  - Error: `BusinessException(AppStatus.DATA_NOT_FOUND, "Document status DELIVERED not found.")`
- `DocumentRequestRepository.findDocumentStatusIdByCode`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.markDocumentRequestDeliveredIfDelivering`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `DocumentRequestRepository.markDeliveryDeliveredByRequestNo`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationService.sendNotification`
- `SendNotificationService.sendNotification` — เงื่อนไข: `null != fcmNotificationEntity) {`
- `FcmRepository.findAllAccountHaveFcmByUuid` — เงื่อนไข: `!listRecord.isEmpty()){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.insert` — เงื่อนไข: `rowAffected == 0){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `SendNotificationRepository.countNotificationByMUUID`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GlobalEventPublisher.publishSenderFcmNotification`
- `DocumentRenewalDetailService.hasSuccessfulDelivery` — เงื่อนไข: `!(rawEvents instanceof List)) {`; `!(rawEvent instanceof Map)) {`; `!unsuccessful && ("501".equals(statusCode)`
- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_admin_users` | R |
| `m_delivery` | R, U |
| `m_document_request` | R, U |
| `m_document_status` | R |
| `m_document_transaction` | R |
| `m_documents` | R |
| `m_fcm_notifications` | R |
| `m_mobile_users` | R |
| `m_send_notifications` | C, R |

**ผลข้างเคียง/ระบบภายนอก:** Event publisher, Notification, Thailand Post tracking (ขึ้นกับ branch ที่เรียก)

## 73. POST `/v1/list-banner`

ต้นทาง: [BannerController.listBanner](../src/main/java/com/seaman/controller/BannerController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody BannerRq request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `BannerService.getAllBanner` — เงื่อนไข: `startNum < 0){`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL," {size} can not more than {lastNum}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `BannerRepository.listAllBanner`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `BannerRepository.getTotalRecord`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_banners` | R |

## 74. POST `/v1/banner/add`

ต้นทาง: [BannerController.createBanner](../src/main/java/com/seaman/controller/BannerController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody BannerRq request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `BannerService.insertBanner` — เงื่อนไข: `!bannerRepository.listBannerByFileName(request.getBannerFileName())){`; `bannerRepository.insertBanner(entity)) {`; `!"".equals(request.getBannerFromFile()) || null != request.getBannerFromFile()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL," Banner name already exist. ")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `BannerRepository.listBannerByFileName` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `BannerRepository.insertBanner` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `BannerRepository.getMaxId`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_banners` | R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3 (ขึ้นกับ branch ที่เรียก)

## 75. POST `/v1/banner/delete`

ต้นทาง: [BannerController.deleteCourse](../src/main/java/com/seaman/controller/BannerController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody BannerRq request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `BannerService.deleteBanner` — เงื่อนไข: `bannerRepository.listById(bannerId.toString())!=null){`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `BannerRepository.listById` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "{banner_id} does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `BannerRepository.deleteBanner` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_banners` | D, R |

## 76. GET `/v1/banner/preview/{id}`

ต้นทาง: [BannerController.previewBanner](../src/main/java/com/seaman/controller/BannerController.java)

**Input / signature**

```java
@PathVariable String id
```

**Business logic และการเรียกต่อ**

- `BannerService.previewBanner`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `BannerRepository.listById` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "{banner_id} does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_banners` | R |

**ผลข้างเคียง/ระบบภายนอก:** Object storage / S3 (ขึ้นกับ branch ที่เรียก)

## 77. POST `/v1/list-group`

ต้นทาง: [GroupController.login](../src/main/java/com/seaman/controller/GroupController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody GroupRequest request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupService.getAllGroup` — เงื่อนไข: `lastNum < 0){`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL," {size} can not more than {lastNum}.")`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupRepository.listAllGroup` — เงื่อนไข: `request.getGroupName()!=null){`; `request.getGroupStatus()!=null){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupRepository.listAllGroupCount` — เงื่อนไข: `request.getGroupName()!=null){`; `request.getGroupStatus()!=null){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupRepository.getTotalData`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 78. GET `/v1/list-group/{id}`

ต้นทาง: [GroupController.listCourseById](../src/main/java/com/seaman/controller/GroupController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @PathVariable String id
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupService.getGroupById`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupRepository.listById` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "Group ID does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupRepository.listRoleName`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_groups` | R |
| `m_groups_map_autholist` | R |

## 79. POST `/v1/group/add`

ต้นทาง: [GroupController.createCourse](../src/main/java/com/seaman/controller/GroupController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody GroupRequest request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupService.createGroup` — เงื่อนไข: `groupRepository.insert(entity)) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupRepository.getMaxId`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_groups` | R |

## 80. POST `/v1/group/update`

ต้นทาง: [GroupController.updateCourse](../src/main/java/com/seaman/controller/GroupController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody GroupRoleRq request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupService.updateGroup` — เงื่อนไข: `groupRepository.listByIdRole(request.getGroupId().toString())!=null){`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupRepository.update` — เงื่อนไข: `group.getGroupName()!=null){`; `group.getGroupDesc()!=null){`; `group.getGroupName()!=null){`; `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "groupId does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupRepository.listByIdRole` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "Group ID does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupRepository.deleteRole` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupRepository.insertRole` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## 81. POST `/v1/group/delete`

ต้นทาง: [GroupController.deleteCourse](../src/main/java/com/seaman/controller/GroupController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody GroupRequest request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupService.deleteGroup` — เงื่อนไข: `hasUserByGroupId){`; `groupRepository.listByIdRole(groupId)!=null){`; `groupRepository.listById(groupId)!=null){`
  - Error: `BusinessException(AppStatus.USER_IS_USE_GROUP_BY_ID, errorMessage)`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupRepository.countUserUseByGroupId` — เงื่อนไข: `listRecord >= 1) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupRepository.findById` — เงื่อนไข: `!listAll.isEmpty()){`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupRepository.listByIdRole` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "Group ID does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupRepository.deleteRole` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupRepository.listById` — เงื่อนไข: `listRecord != null && !listRecord.isEmpty()) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, "Group ID does not exist")`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupRepository.delete` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| `m_admin_users` | R |
| `m_groups` | R |

## 82. POST `/v1/group/add-detail`

ต้นทาง: [GroupController.createGroupRole](../src/main/java/com/seaman/controller/GroupController.java)

**Input / signature**

```java
HttpServletRequest httpServletRequest, @Valid @RequestBody GroupRoleRq request
```

**Business logic และการเรียกต่อ**

- `MessageCodeService.getMessageDescription` — เงื่อนไข: `msgCode.equals(entity.getMessageCode())) {`
- `MessageCodeRepository.findAll`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupService.createGroupRole`
  - Error: `BusinessException(AppStatus.EXCEPTION_GLOBAL, ex.getMessage())`
- `TransactionLogsService.insert` — เงื่อนไข: `authorization != null){`
- `TransactionLogsRepository.insert` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `GroupRepository.insertRole` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`
- `TransactionLogsService.update`
- `TransactionLogsRepository.update` — เงื่อนไข: `rowAffected > 0) {`
  - Error: `BusinessException(AppStatus.EXCEPTION_DATABASE, ex.getMessage())`

**ตารางที่พบ (รวม logging/message ที่เรียกผ่าน service)**

| Table | Operations |
|---|---|
| ไม่พบ SQL ใน call chain ที่ไล่ได้ | — |

## Table → API

ตารางนี้แสดง SQL ที่ไล่พบจาก endpoint ไม่รวม auth interceptor ที่แสดงแยกด้านบน

### `districts`

- GET `/v1/document-renewals/{requestNo}`
- GET `/v1/document-request-detail`

### `information_schema.columns`

- GET `/v1/document-request-detail`

### `m_admin_users`

- GET `/v1/document-renewals/{requestNo}/tracking`
- GET `/v1/document-renewals/{requestNo}`
- GET `/v1/document-request-detail`
- POST `/v1/admin/add`
- POST `/v1/admin/delete`
- POST `/v1/admin/update-password`
- POST `/v1/admin/update`
- POST `/v1/document-request-dept-result`
- POST `/v1/document-request-pickup-action`
- POST `/v1/group/delete`
- POST `/v1/list-admin`
- POST `/v1/login`

### `m_banners`

- GET `/v1/banner/preview/{id}`
- POST `/v1/banner/add`
- POST `/v1/banner/delete`
- POST `/v1/list-banner`

### `m_certificates`

- DELETE `/v1/documents/certification/delete`
- GET `/v1/cert-user-preview`
- GET `/v1/documents/certification/edit`
- POST `/v1/cert-type-cot`
- POST `/v1/cert-type-document`
- POST `/v1/documents/certification/create`
- POST `/v1/documents/certification/update`

### `m_companys`

- GET `/v1/document-renewals/{requestNo}`
- GET `/v1/profile`
- GET `/v1/user-mobile/profile/image`
- GET `/v1/user-mobile/profile`
- POST `/v1/user-mobile/list`

### `m_course_name`

- GET `/v1/master/course-name`

### `m_delivery`

- GET `/v1/document-renewals/{requestNo}/tracking`
- GET `/v1/document-renewals/{requestNo}`
- GET `/v1/document-request-detail`
- POST `/v1/document-request-pickup-action`

### `m_delivery_address`

- GET `/v1/document-renewals/{requestNo}`
- GET `/v1/document-request-detail`

### `m_document_master_request_item`

- GET `/v1/document-renewals/{requestNo}`
- GET `/v1/document-request-detail`
- POST `/v1/document-request-action/{requestNo}/{action}`
- POST `/v1/document-request-attachment-upload`
- POST `/v1/document-request-inspection`

### `m_document_request`

- GET `/v1/document-renewals/{requestNo}/tracking`
- GET `/v1/document-renewals/{requestNo}`
- GET `/v1/document-request-attachment-file`
- GET `/v1/document-request-detail`
- POST `/v1/document-request-action/{requestNo}/{action}`
- POST `/v1/document-request-attachment-upload`
- POST `/v1/document-request-dept-result`
- POST `/v1/document-request-inspection`
- POST `/v1/document-request-pickup-action`

### `m_document_request_item_files`

- GET `/v1/document-renewals/{requestNo}`
- GET `/v1/document-request-attachment-file`
- POST `/v1/document-request-attachment-upload`

### `m_document_request_items`

- GET `/v1/document-renewals/{requestNo}`
- GET `/v1/document-request-attachment-file`
- GET `/v1/document-request-detail`
- POST `/v1/document-request-action/{requestNo}/{action}`
- POST `/v1/document-request-attachment-upload`
- POST `/v1/document-request-inspection`

### `m_document_setting_requires`

- GET `/v1/document-renewals/{requestNo}`
- GET `/v1/document-request-attachment-file`
- GET `/v1/document-request-detail`
- POST `/v1/document-request-action/{requestNo}/{action}`
- POST `/v1/document-request-attachment-upload`
- POST `/v1/document-request-inspection`

### `m_document_status`

- GET `/v1/document-renewals/{requestNo}/tracking`
- GET `/v1/document-renewals/{requestNo}`
- GET `/v1/document-request-detail`
- POST `/v1/document-request-action/{requestNo}/{action}`
- POST `/v1/document-request-attachment-upload`
- POST `/v1/document-request-dept-result`
- POST `/v1/document-request-inspection`
- POST `/v1/document-request-pickup-action`

### `m_document_transaction`

- GET `/v1/document-renewals/{requestNo}/tracking`
- GET `/v1/document-renewals/{requestNo}`
- GET `/v1/document-request-detail`
- POST `/v1/document-request-action/{requestNo}/{action}`
- POST `/v1/document-request-dept-result`
- POST `/v1/document-request-pickup-action`

### `m_documents`

- GET `/v1/document-renewals/{requestNo}/tracking`
- GET `/v1/document-renewals/{requestNo}`
- GET `/v1/document-request-detail`
- GET `/v1/master/documents`
- POST `/v1/cert-type-cot`
- POST `/v1/cert-type-document`
- POST `/v1/document-request-action/{requestNo}/{action}`
- POST `/v1/document-request-attachment-upload`
- POST `/v1/document-request-dept-result`
- POST `/v1/document-request-inspection`
- POST `/v1/document-request-pickup-action`

### `m_fcm_notifications`

- DELETE `/v1/documents/certification/delete`
- GET `/v1/document-renewals/{requestNo}/tracking`
- POST `/v1/document-request-action/{requestNo}/{action}`
- POST `/v1/document-request-dept-result`
- POST `/v1/document-request-inspection`
- POST `/v1/document-request-pickup-action`
- POST `/v1/documents/certification/create`
- POST `/v1/documents/certification/update`
- POST `/v1/news/add`
- POST `/v1/news/update`
- POST `/v1/vouchers/add`

### `m_forms`

- GET `/v1/from-download`
- GET `/v1/list-form/{id}`
- POST `/v1/form/add`
- POST `/v1/form/delete`
- POST `/v1/form/update`
- POST `/v1/list-form`

### `m_groups`

- GET `/v1/list-group/{id}`
- GET `/v1/profile`
- POST `/v1/group/add`
- POST `/v1/group/delete`

### `m_groups_map_autholist`

- GET `/v1/list-group/{id}`

### `m_menus`

- GET `/v1/master/menu`

### `m_mobile_users`

- DELETE `/v1/documents/certification/delete`
- GET `/v1/document-renewals/{requestNo}/tracking`
- GET `/v1/document-renewals/{requestNo}`
- GET `/v1/document-request-detail`
- GET `/v1/smartseaman-code-list`
- GET `/v1/user-mobile/profile/image`
- GET `/v1/user-mobile/profile`
- POST `/v1/document-request-action/{requestNo}/{action}`
- POST `/v1/document-request-dept-result`
- POST `/v1/document-request-inspection`
- POST `/v1/document-request-pickup-action`
- POST `/v1/documents/certification/create`
- POST `/v1/documents/certification/update`
- POST `/v1/news/add`
- POST `/v1/news/update`
- POST `/v1/user-mobile/list`
- POST `/v1/vouchers/add`

### `m_news`

- GET `/v1/list-news/{id}`
- GET `/v1/news/preview/{id}`
- POST `/v1/list-news`
- POST `/v1/news/add/manual`
- POST `/v1/news/add`
- POST `/v1/news/delete`
- POST `/v1/news/update`

### `m_positions`

- GET `/v1/document-renewals/{requestNo}`
- GET `/v1/profile`
- GET `/v1/user-mobile/profile/image`
- GET `/v1/user-mobile/profile`
- POST `/v1/user-mobile/list`

### `m_send_notifications`

- DELETE `/v1/documents/certification/delete`
- DELETE `/v1/vouchers/delete`
- GET `/v1/document-renewals/{requestNo}/tracking`
- POST `/v1/document-request-action/{requestNo}/{action}`
- POST `/v1/document-request-dept-result`
- POST `/v1/document-request-inspection`
- POST `/v1/document-request-pickup-action`
- POST `/v1/documents/certification/create`
- POST `/v1/documents/certification/update`
- POST `/v1/news/add/manual`
- POST `/v1/news/add`
- POST `/v1/news/delete`
- POST `/v1/news/update`
- POST `/v1/send-noti/news`
- POST `/v1/vouchers/add`

### `m_voucher_details`

- DELETE `/v1/vouchers/delete`
- POST `/v1/vouchers/add`
- POST `/v1/vouchers`

### `m_vouchers`

- DELETE `/v1/vouchers/delete`
- POST `/v1/vouchers/add`
- POST `/v1/vouchers`

### `provinces`

- GET `/v1/document-renewals/{requestNo}`
- GET `/v1/document-request-detail`

### `subdistricts`

- GET `/v1/document-renewals/{requestNo}`
- GET `/v1/document-request-detail`

## การตรวจสอบเอกสาร

ตรวจจำนวน mapping ที่ไม่ถูก comment และความไม่ซ้ำของ method/path ด้วย static extraction ไม่ได้รัน integration test; method overload, event listener และ SQL ที่ประกอบแบบ dynamic อาจต้องตรวจเพิ่มจาก source link ก่อนใช้เป็น contract รับประกันพฤติกรรม


## Transaction channel notes (2026-11-14)

Apply ../mobile-api/migrations/004_document_transaction_channel_notes.sql before
this API update. DocumentRequestRepository writes note_mobile (customer-facing
Thai action messages) and note_web (original Web metadata, or action message when
no metadata) alongside unchanged legacy note. Web responses retain note using
COALESCE(note_web,note), including pickup/received dates and tracking metadata.
Mobile Go returns only note_mobile through its existing timeline.note field.
No automatic history backfill or frontend contract change.


### SUBMIT_TO_DEPT notes

For new SUBMIT_TO_DEPT transactions, omitted/blank notes default to
`ส่งคำขอไปยังกรมเจ้าท่าแล้ว` in both note and note_web. An explicit note is
preserved in both fields. note_mobile remains `อยู่ระหว่างรอผลจากกรมเจ้าท่า`.
Existing transactions are unchanged; apply migration 004 before deploying.
