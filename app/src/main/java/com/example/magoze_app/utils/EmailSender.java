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

public class EmailSender extends AsyncTask<Void, Void, String> {

    private Context context;
    private String emailRecipient;
    private String subject;
    private String messageBody;

    // Cấu hình email gửi đi
    // LƯU Ý: Bạn hãy kiểm tra kỹ xem email là "magore" hay "magoze"
    private static final String EMAIL_SENDER = "mangore.app@gmail.com";
    
    // Mật khẩu ứng dụng (App Password)
    private static final String EMAIL_PASSWORD = "scnlvubrvdrghoua"; 

    public EmailSender(Context context, String emailRecipient, String subject, String messageBody) {
        this.context = context;
        this.emailRecipient = emailRecipient;
        this.subject = subject;
        this.messageBody = messageBody;
    }

    @Override
    protected String doInBackground(Void... params) {
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.socketFactory.port", "465");
        props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.port", "465");

        Session session = Session.getInstance(props, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL_SENDER, EMAIL_PASSWORD);
            }
        });

        try {
            MimeMessage mm = new MimeMessage(session);
            // Thêm tên hiển thị "Magoze App" cho chuyên nghiệp
            mm.setFrom(new InternetAddress(EMAIL_SENDER, "Magore"));
            mm.addRecipient(Message.RecipientType.TO, new InternetAddress(emailRecipient));
            mm.setSubject(subject);
            mm.setText(messageBody);
            Transport.send(mm);
            return "Success";
        } catch (Exception e) {
            e.printStackTrace();
            return e.getMessage(); // Trả về nội dung lỗi
        }
    }

    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);
        if ("Success".equals(result)) {
            // Đã mở lại dòng thông báo này
            Toast.makeText(context, "Email đã được gửi thành công!", Toast.LENGTH_SHORT).show();
        } else {
            // Hiển thị lỗi cụ thể để dễ debug
            Toast.makeText(context, "Gửi mail lỗi: " + result, Toast.LENGTH_LONG).show();
            Log.e("EmailSender", "Error sending email: " + result);
        }
    }
}
