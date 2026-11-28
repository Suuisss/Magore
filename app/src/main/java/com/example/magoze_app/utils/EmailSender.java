package com.example.magoze_app.utils;

import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;
import android.widget.Toast;

import java.util.Properties;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

/**
 * Class EmailSender
 * CHỨC NĂNG: Gửi email tự động trong nền (background) để không làm đơ ứng dụng.
 * CÁCH HOẠT ĐỘNG: Sử dụng JavaMail API và AsyncTask để kết nối đến SMTP Server của Google.
 */
public class EmailSender extends AsyncTask<Void, Void, String> {

    // Thông tin cần thiết để gửi email
    private Context context; // Ngữ cảnh ứng dụng (để hiển thị Toast)
    private String emailRecipient; // Email người nhận
    private String subject; // Tiêu đề email
    private String messageBody; // Nội dung email

    // Cấu hình tài khoản gửi đi (Admin Email)
    // email hệ thống dùng để gửi thông báo tự động
    private static final String EMAIL_SENDER = "mangore.app@gmail.com";
    
    // Mật khẩu ứng dụng (App Password) - Không phải mật khẩu đăng nhập Gmail thường
    private static final String EMAIL_PASSWORD = "scnlvubrvdrghoua"; 

    // Constructor: Nhận thông tin từ bên ngoài truyền vào
    public EmailSender(Context context, String emailRecipient, String subject, String messageBody) {
        this.context = context;
        this.emailRecipient = emailRecipient;
        this.subject = subject;
        this.messageBody = messageBody;
    }

    /**
     * Hàm chạy ngầm (Background Thread)
     * Đây là nơi thực hiện việc gửi email tốn thời gian
     */
    @Override
    protected String doInBackground(Void... params) {
        // 1. Cấu hình thông số kết nối đến Server Gmail
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com"); // Server gửi thư của Google
        props.put("mail.smtp.socketFactory.port", "465"); // Cổng bảo mật SSL
        props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        props.put("mail.smtp.auth", "true"); // Yêu cầu đăng nhập
        props.put("mail.smtp.port", "465");

        // 2. Tạo phiên làm việc (Session) và đăng nhập
        Session session = Session.getInstance(props, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL_SENDER, EMAIL_PASSWORD);
            }
        });

        try {
            // 3. Tạo nội dung thư (Message)
            MimeMessage mm = new MimeMessage(session);
            // Đặt tên người gửi là "Mangore"
            mm.setFrom(new InternetAddress(EMAIL_SENDER, "Mangore"));
            // Đặt người nhận
            mm.addRecipient(Message.RecipientType.TO, new InternetAddress(emailRecipient));
            // Đặt tiêu đề và nội dung
            mm.setSubject(subject);
            mm.setText(messageBody);

            // 4. Gửi thư đi
            Transport.send(mm);
            return "Success"; // Trả về thành công
        } catch (Exception e) {
            e.printStackTrace();
            return e.getMessage(); // Trả về nội dung lỗi nếu thất bại
        }
    }

    /**
     * Hàm chạy sau khi gửi xong (UI Thread)
     * Dùng để thông báo kết quả cho người dùng xem
     */
    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);
        if ("Success".equals(result)) {
            // Nếu thành công -> Hiện thông báo nhỏ
            Toast.makeText(context, "Email đã được gửi thành công!", Toast.LENGTH_SHORT).show();
        } else {
            // Nếu thất bại -> Hiện lỗi để kiểm tra
            Toast.makeText(context, "Gửi mail lỗi: " + result, Toast.LENGTH_LONG).show();
            Log.e("EmailSender", "Error sending email: " + result);
        }
    }
}
