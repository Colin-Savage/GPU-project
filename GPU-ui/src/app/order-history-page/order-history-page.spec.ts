import { ComponentFixture, TestBed } from '@angular/core/testing';
import { OrderHistoryPage } from './order-history-page';
import { provideRouter } from '@angular/router';

describe('OrderHistoryPage', () => {
  let component: OrderHistoryPage;
  let fixture: ComponentFixture<OrderHistoryPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [OrderHistoryPage],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(OrderHistoryPage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
