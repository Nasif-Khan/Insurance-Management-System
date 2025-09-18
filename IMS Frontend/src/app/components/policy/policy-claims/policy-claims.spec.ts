import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PolicyClaims } from './policy-claims';

describe('PolicyClaims', () => {
  let component: PolicyClaims;
  let fixture: ComponentFixture<PolicyClaims>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PolicyClaims]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PolicyClaims);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
