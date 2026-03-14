// ==========================================================
// 1. DECORATOR PATTERN: Quản lý thông tin và dịch vụ đóng gói
// ==========================================================
interface OrderComponent {
    String getDescription();
    double getCost();
}

class BasicOrder implements OrderComponent {
    @Override
    public String getDescription() { return "Đơn hàng cơ bản"; }
    
    @Override
    public double getCost() { return 100.0; } // Giá gốc 100$
}

abstract class OrderDecorator implements OrderComponent {
    protected OrderComponent decoratedOrder;
    public OrderDecorator(OrderComponent order) { this.decoratedOrder = order; }
    
    @Override
    public String getDescription() { return decoratedOrder.getDescription(); }
    
    @Override
    public double getCost() { return decoratedOrder.getCost(); }
}

class GiftWrapDecorator extends OrderDecorator {
    public GiftWrapDecorator(OrderComponent order) { super(order); }
    
    @Override
    public String getDescription() { return super.getDescription() + ", có bọc Quà tặng"; }
    
    @Override
    public double getCost() { return super.getCost() + 15.0; } // Thêm 15$ bọc quà
}

// ==========================================================
// 2. STRATEGY PATTERN: Quản lý phương thức giao hàng
// ==========================================================
interface ShippingStrategy {
    void handleShipping();
}

class StandardShipping implements ShippingStrategy {
    @Override
    public void handleShipping() {
        System.out.println("   [Strategy] Đang vận chuyển TIÊU CHUẨN (Dự kiến 3-5 ngày).");
    }
}

class ExpressShipping implements ShippingStrategy {
    @Override
    public void handleShipping() {
        System.out.println("   [Strategy] Đang vận chuyển HỎA TỐC (Giao ngay trong ngày).");
    }
}

// ==========================================================
// 3. STATE PATTERN: Quản lý vòng đời trạng thái Đơn hàng
// ==========================================================
interface OrderState {
    void process(Order context);
    void cancel(Order context);
}

class NewState implements OrderState {
    @Override
    public void process(Order context) {
        System.out.println("\n[STATE: MỚI TẠO] -> Kiểm tra thông tin đơn hàng...");
        System.out.println("   Thông tin: " + context.getOrderData().getDescription());
        System.out.println("   Tổng tiền: $" + context.getOrderData().getCost());
        System.out.println("   >> Thông tin hợp lệ. Chuyển sang: ĐANG XỬ LÝ.");
        context.setState(new ProcessingState());
    }

    @Override
    public void cancel(Order context) {
        System.out.println("\n[HỦY ĐƠN] Hủy đơn hàng Mới Tạo thành công. (Chưa cần hoàn tiền).");
        context.setState(new CancelledState());
    }
}

class ProcessingState implements OrderState {
    @Override
    public void process(Order context) {
        System.out.println("\n[STATE: ĐANG XỬ LÝ] -> Đang đóng gói và vận chuyển.");
        // Gọi Strategy để vận chuyển
        if (context.getShippingStrategy() != null) {
            context.getShippingStrategy().handleShipping();
        }
        System.out.println("   >> Hàng đã được gửi đi. Chuyển sang: ĐÃ GIAO.");
        context.setState(new DeliveredState());
    }

    @Override
    public void cancel(Order context) {
        System.out.println("\n[HỦY ĐƠN] Đơn hàng đang xử lý. Tiến hành thu hồi và hoàn tiền...");
        context.setState(new CancelledState());
        context.getState().process(context); // Kích hoạt quy trình xử lý của trạng thái Hủy
    }
}

class DeliveredState implements OrderState {
    @Override
    public void process(Order context) {
        System.out.println("\n[STATE: ĐÃ GIAO] -> Đơn hàng đã giao thành công! Cập nhật hệ thống.");
    }

    @Override
    public void cancel(Order context) {
        System.out.println("\n[LỖI] Không thể hủy vì đơn hàng đã được giao thành công cho khách.");
    }
}

class CancelledState implements OrderState {
    @Override
    public void process(Order context) {
        System.out.println("\n[STATE: ĐÃ HỦY] -> Kích hoạt lệnh hoàn tiền $" + context.getOrderData().getCost() + " cho khách hàng.");
    }

    @Override
    public void cancel(Order context) {
        System.out.println("\n[LỖI] Đơn hàng này đã bị hủy từ trước.");
    }
}

// ==========================================================
// 4. LỚP CONTEXT: Đối tượng Đơn Hàng (Order)
// ==========================================================
class Order {
    private OrderState state;
    private OrderComponent orderData;
    private ShippingStrategy shippingStrategy;

    public Order(OrderComponent orderData, ShippingStrategy shippingStrategy) {
        this.orderData = orderData;
        this.shippingStrategy = shippingStrategy;
        this.state = new NewState(); // Trạng thái mặc định ban đầu là Mới Tạo
    }

    public void setState(OrderState state) { this.state = state; }
    public OrderState getState() { return state; }
    public OrderComponent getOrderData() { return orderData; }
    public ShippingStrategy getShippingStrategy() { return shippingStrategy; }

    // Chuyển sang bước tiếp theo
    public void nextAction() {
        state.process(this);
    }

    // Yêu cầu hủy đơn
    public void cancelAction() {
        state.cancel(this);
    }
}

// ==========================================================
// 5. DEMO (Chạy mô phỏng)
// ==========================================================
public class Main {
    public static void main(String[] args) {
        // --- TRƯỜNG HỢP 1: Luồng đơn hàng thành công hoàn hảo ---
        System.out.println("========== TRƯỜNG HỢP 1: ĐƠN HÀNG THÀNH CÔNG ==========");
        // Khách tạo đơn, dùng Decorator để đòi bọc quà và Strategy để chọn Giao hỏa tốc
        OrderComponent myOrder = new GiftWrapDecorator(new BasicOrder());
        ShippingStrategy express = new ExpressShipping();
        
        Order flowSuccessOrder = new Order(myOrder, express);
        
        flowSuccessOrder.nextAction();   // Đang mới tạo -> Chuyển sang Đang xử lý
        flowSuccessOrder.nextAction();   // Đang xử lý -> Vận chuyển hỏa tốc -> Chuyển Trạng thái Đã giao
        flowSuccessOrder.nextAction();   // Cập nhật thành công Đã giao
        flowSuccessOrder.cancelAction(); // Khách cố tình đòi hủy khi đã giao -> Không 

        // --- TRƯỜNG HỢP 2: Đơn hàng bị hủy giữa chừng ---
        System.out.println("\n========== TRƯỜNG HỢP 2: ĐƠN HÀNG BỊ HỦY ==========");
        OrderComponent normalOrder = new BasicOrder();
        ShippingStrategy standard = new StandardShipping();
        
        Order flowCancelledOrder = new Order(normalOrder, standard);
        
        flowCancelledOrder.nextAction();   // Đang ở trạng thái mới tạo, kiểm tra xong
        flowCancelledOrder.cancelAction(); // Khách đổi ý, yêu cầu hủy ngay vòng "Đang xử lý"
    }
}
