import { ComponentFixture, TestBed } from '@angular/core/testing';
import { RegisterPage } from './register-page';
import { provideRouter } from '@angular/router';
import { CustomerService } from '../services/customer.service';
import { of } from 'rxjs';

describe('RegisterPage', () => {
  let component: RegisterPage;
  let fixture: ComponentFixture<RegisterPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RegisterPage],
      providers: [
        provideRouter([]),
        { provide: CustomerService, useValue: { createCustomer: () => of({}) } },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(RegisterPage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('offers support and compliance without an operations registration option', () => {
    expect(component.roles.map(({ value }) => value)).toEqual([
      'CUSTOMER',
      'SUPPORT',
      'COMMERCIAL',
      'COMPLIANCE',
    ]);
  });

  it('rejects passwords shorter than eight characters', () => {
    component.password = 'short7';

    component.submit();

    expect(component.errorMessage).toBe('Password must be at least 8 characters.');
  });
});
