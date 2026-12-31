# Test Data

## Mother with builder

```java
public final class OrderMother {

    private OrderMother() {}

    public static Builder anOpenOrder() {

        return new Builder(OrderStatus.OPEN);
    }

    public static Builder aShippedOrder() {

        return new Builder(OrderStatus.SHIPPED);
    }

    public static final class Builder {

        private final OrderStatus status;
        private String reference = "ORDER-1";
        private int units = 1;

        private Builder(OrderStatus status) {

            this.status = status;
        }

        public Builder withUnits(int units) {

            this.units = units;
            return this;
        }

        public Order build() {

            return new Order(reference, status, units);
        }
    }
}
```

## Use case test that reads it

```java
@ExtendWith(MockitoExtension.class)
@DisplayName("CancelOrderUsecase Tests")
class CancelOrderUsecaseTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private CancelOrderUsecase cancelOrderUsecase;

    @Captor
    private ArgumentCaptor<Order> savedOrder;

    @Test
    void tryCancel_whenOrderIsOpen_thenSaveItCancelledWithItsUnits() {

        Order order = anOpenOrder().withUnits(3).build();
        when(orderRepository.findByReference(order.reference())).thenReturn(Optional.of(order));

        cancelOrderUsecase.execute(order.reference());

        verify(orderRepository).save(savedOrder.capture());
        assertThat(savedOrder.getValue().status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(savedOrder.getValue().units()).isEqualTo(3);
    }

    @Test
    void tryCancel_whenOrderIsShipped_thenThrowOrderNotCancellableAndSaveNothing() {

        Order order = aShippedOrder().build();
        when(orderRepository.findByReference(order.reference())).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> cancelOrderUsecase.execute(order.reference()))
                .extracting("code")
                .isEqualTo(OrderErrorCode.ORDER_NOT_CANCELLABLE);

        verify(orderRepository, never()).save(any());
    }
}
```
