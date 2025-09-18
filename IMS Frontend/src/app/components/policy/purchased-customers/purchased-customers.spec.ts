import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PurchasedCustomers } from './purchased-customers';

describe('PurchasedCustomers', () => {
  let component: PurchasedCustomers;
  let fixture: ComponentFixture<PurchasedCustomers>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PurchasedCustomers]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PurchasedCustomers);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
