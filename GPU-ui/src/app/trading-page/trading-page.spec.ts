import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TradingPage } from './trading-page';
import { provideRouter } from '@angular/router';

describe('TradingPage', () => {
  let component: TradingPage;
  let fixture: ComponentFixture<TradingPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TradingPage],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(TradingPage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
