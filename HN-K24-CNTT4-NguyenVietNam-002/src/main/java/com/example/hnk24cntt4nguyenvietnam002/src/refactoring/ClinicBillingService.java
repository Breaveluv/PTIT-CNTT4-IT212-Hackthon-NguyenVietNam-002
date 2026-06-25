package com.example.hnk24cntt4nguyenvietnam002.src.refactoring;

/**
 * Các Interface Strategy để đảm bảo tính đóng gói và mở rộng (OCP)
 */
interface InsuranceStrategy {
    double applyDiscount(double amount);
}

interface PaymentGateway {
    void process(double amount);
}

interface NotificationService {
    void sendNotification(Patient patient, double amount);
}

/**
 * Các triển khai cụ thể cho Bảo hiểm
 */
class BHYTInsurance implements InsuranceStrategy {
    @Override
    public double applyDiscount(double amount) {
        return amount * 0.2;
    }
}

class BaoVietInsurance implements InsuranceStrategy {
    @Override
    public double applyDiscount(double amount) {
        return amount - 500000;
    }
}

/**
 * Các triển khai cụ thể cho Cổng thanh toán
 */
class VNPayPayment implements PaymentGateway {
    @Override
    public void process(double amount) {
        System.out.println("Routing to VNPay Health portal... Amount: " + amount);
    }
}

class CashPayment implements PaymentGateway {
    @Override
    public void process(double amount) {
        System.out.println("Print receipt for counter... Amount: " + amount);
    }
}

/**
 * Các triển khai cụ thể cho Thông báo
 */
class SMSNotification implements NotificationService {
    @Override
    public void sendNotification(Patient patient, double amount) {
        System.out.println("Sending SMS to " + patient.getPhone() + " for billing info: " + amount);
    }
}

/**
 * Lớp dịch vụ chính đã được tái cấu trúc
 */
public class ClinicBillingService {
    
    public Invoice calculateAndPay(Patient patient, 
                                 VisitRecord visit, 
                                 InsuranceStrategy insurance, 
                                 PaymentGateway payment,
                                 NotificationService notification) {
        
        if (!patient.isActive()) {
            throw new RuntimeException("Patient record locked");
        }

        // 1. Tính tổng phí gốc (Logic nghiệp vụ cố định)
        double totalFee = visit.getBaseFee();
        for (ServiceItem item : visit.getExtraServices()) {
            totalFee += item.getFee();
        }

        // 2. Áp dụng bảo hiểm (OCP: Không cần sửa hàm này khi thêm loại bảo hiểm mới)
        if (insurance != null) {
            totalFee = insurance.applyDiscount(totalFee);
        }

        // 3. Xử lý thanh toán (OCP: Không cần sửa hàm này khi thêm cổng thanh toán mới)
        if (payment != null) {
            payment.process(totalFee);
        } else {
            throw new RuntimeException("Payment method required");
        }

        // 4. Gửi thông báo (OCP: Không cần sửa hàm này khi đổi phương thức thông báo)
        if (notification != null) {
            notification.sendNotification(patient, totalFee);
        }

        return new Invoice(patient, totalFee, "PAID");
    }
}
