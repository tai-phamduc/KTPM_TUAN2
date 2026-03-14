// ==========================================================
// 1. DECORATOR PATTERN: Quản lý và cộng dồn các loại thuế
// ==========================================================
interface Product {
    String getDescription();
    double getPrice();
    double getBasePrice();
}

class BaseProduct implements Product {
    private String name;
    private double basePrice;

    public BaseProduct(String name, double basePrice) {
        this.name = name;
        this.basePrice = basePrice;
    }

    @Override
    public String getDescription() { return name; }
    
    @Override
    public double getPrice() { return basePrice; }

    @Override
    public double getBasePrice() { return basePrice; }
}

abstract class TaxDecorator implements Product {
    protected Product decoratedProduct;
    public TaxDecorator(Product product) { this.decoratedProduct = product; }
    
    @Override
    public String getDescription() { return decoratedProduct.getDescription(); }
    
    @Override
    public double getPrice() { return decoratedProduct.getPrice(); }

    @Override
    public double getBasePrice() { return decoratedProduct.getBasePrice(); }
}

class VATTaxDecorator extends TaxDecorator {
    public VATTaxDecorator(Product product) { super(product); }
    
    @Override
    public String getDescription() { return super.getDescription() + " + VAT (10%)"; }
    
    @Override
    public double getPrice() { return super.getPrice() + (super.getBasePrice() * 0.10); } 
}

class LuxuryTaxDecorator extends TaxDecorator {
    public LuxuryTaxDecorator(Product product) { super(product); }
    
    @Override
    public String getDescription() { return super.getDescription() + " + Thuế Xa xỉ (20%)"; }
    
    @Override
    public double getPrice() { return super.getPrice() + (super.getBasePrice() * 0.20); } 
}

class ConsumptionTaxDecorator extends TaxDecorator {
    public ConsumptionTaxDecorator(Product product) { super(product); }
    
    @Override
    public String getDescription() { return super.getDescription() + " + Thuế Tiêu thụ (5%)"; }
    
    @Override
    public double getPrice() { return super.getPrice() + (super.getBasePrice() * 0.05); } 
}

// ==========================================================
// 2. STRATEGY PATTERN: Chính sách thanh toán/miễn trừ thuế
// ==========================================================
interface TaxPolicyStrategy {
    double applyPolicy(double currentTotal, double basePrice);
}

class StandardTaxPolicy implements TaxPolicyStrategy {
    @Override
    public double applyPolicy(double currentTotal, double basePrice) {
        System.out.println("   [Strategy] Khách hàng tiêu chuẩn. Áp dụng toàn bộ thuế.");
        return currentTotal;
    }
}

class TouristTaxExemptionPolicy implements TaxPolicyStrategy {
    @Override
    public double applyPolicy(double currentTotal, double basePrice) {
        System.out.println("   [Strategy] Khách du lịch nước ngoài. Được miến/Hoàn thuế VAT (-10% giá gốc).");
        return currentTotal - (basePrice * 0.10); 
    }
}

// ==========================================================
// 3. STATE PATTERN: Quản lý vòng đời Hóa đơn (Invoice)
// ==========================================================
interface InvoiceState {
    void calculateFinalAmount(Invoice context);
    void pay(Invoice context);
}

class DraftState implements InvoiceState {
    @Override
    public void calculateFinalAmount(Invoice context) {
        System.out.println("\n[STATE: BẢN NHÁP] -> Bắt đầu chốt hóa đơn và tính toán...");
        System.out.println("   Sản phẩm: " + context.getProduct().getDescription());
        System.out.println("   Giá cộng dồn tất cả các loại thuế: $" + context.getProduct().getPrice());
        
        // Áp dụng chính sách (Strategy)
        double finalAmount = context.getTaxPolicy().applyPolicy(context.getProduct().getPrice(), context.getProduct().getBasePrice());
        context.setFinalAmount(finalAmount);
        
        System.out.println("   >> Chốt số tiền cuối cùng: $" + finalAmount);
        System.out.println("   >> Chuyển sang trạng thái: ĐÃ CHỐT SỔ (Ready To Pay).");
        context.setState(new ReadyToPayState());
    }

    @Override
    public void pay(Invoice context) {
        System.out.println("\n[LỖI] Hóa đơn đang là bản nháp, chưa được tính toán chốt sổ. Không thể thanh toán!");
    }
}

class ReadyToPayState implements InvoiceState {
    @Override
    public void calculateFinalAmount(Invoice context) {
        System.out.println("\n[STATE: ĐÃ CHỐT SỔ] -> Hóa đơn đã được chốt số tiền, không thể tính toán lại.");
    }

    @Override
    public void pay(Invoice context) {
        System.out.println("\n[STATE: ĐÃ CHỐT SỔ] -> Khách hàng tiến hành thanh toán số tiền: $" + context.getFinalAmount());
        System.out.println("   >> Giao dịch thành công! Chuyển sang trạng thái: ĐÃ THANH TOÁN.");
        context.setState(new PaidState());
    }
}

class PaidState implements InvoiceState {
    @Override
    public void calculateFinalAmount(Invoice context) {
        System.out.println("\n[LỖI] Hóa đơn này đã thanh toán xong.");
    }

    @Override
    public void pay(Invoice context) {
        System.out.println("\n[LỖI] Hóa đơn này đã được thanh toán rồi, không thể thanh toán lần 2.");
    }
}

// ==========================================================
// 4. LỚP CONTEXT: Hóa đơn chứa sản phẩm
// ==========================================================
class Invoice {
    private InvoiceState state;
    private Product product;
    private TaxPolicyStrategy taxPolicy;
    private double finalAmount;

    public Invoice(Product product, TaxPolicyStrategy taxPolicy) {
        this.product = product;
        this.taxPolicy = taxPolicy;
        this.state = new DraftState(); // Mặc định ở trạng thái Draft
    }

    public void setState(InvoiceState state) { this.state = state; }
    public Product getProduct() { return product; }
    public TaxPolicyStrategy getTaxPolicy() { return taxPolicy; }
    public void setFinalAmount(double amount) { this.finalAmount = amount; }
    public double getFinalAmount() { return finalAmount; }

    public void finalizeInvoice() {
        state.calculateFinalAmount(this);
    }

    public void payInvoice() {
        state.pay(this);
    }
}

// ==========================================================
// 5. DEMO (Chạy mô phỏng)
// ==========================================================
public class Main {
    public static void main(String[] args) {
        System.out.println("========== CASE 1: NƯỚC HOA XA XỈ (Khách hàng nội địa) ==========");
        // Nước hoa: 200$ -> Chịu thuế VAT (10%) + Thuế Xa xỉ (20%)
        Product perfume = new LuxuryTaxDecorator(
                            new VATTaxDecorator(
                                new BaseProduct("Nước hoa Chanel", 200.0)
                            )
                          );
        TaxPolicyStrategy standardPolicy = new StandardTaxPolicy();
        
        Invoice invoice1 = new Invoice(perfume, standardPolicy);
        invoice1.payInvoice(); // Cố tình thanh toán trước khi chốt -> Lỗi
        invoice1.finalizeInvoice(); // Tính toán và chốt -> Thành công
        invoice1.payInvoice(); // Thanh toán -> Thành công

        System.out.println("\n========== CASE 2: RƯỢU NGOẠI (Khách du lịch quốc tế) ==========");
        // Rượu: 100$ -> Chịu thuế VAT (10%) + Thuế Tiêu thụ (5%) + Thuế Xa xỉ (20%)
        Product wine = new LuxuryTaxDecorator(
                            new ConsumptionTaxDecorator(
                                new VATTaxDecorator(
                                    new BaseProduct("Rượu Chivas", 100.0)
                                )
                            )
                       );
        // Khách du lịch được miễn/hoàn VAT
        TaxPolicyStrategy touristPolicy = new TouristTaxExemptionPolicy();
        
        Invoice invoice2 = new Invoice(wine, touristPolicy);
        invoice2.finalizeInvoice(); // Tính thuế (Sẽ được hoàn 10% VAT nhờ Strategy)
        invoice2.payInvoice();      // Thanh toán thành công
    }
}
