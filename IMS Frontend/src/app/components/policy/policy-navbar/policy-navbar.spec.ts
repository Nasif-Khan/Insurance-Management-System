import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PolicyNavbar } from './policy-navbar';

describe('PolicyNavbar', () => {
  let component: PolicyNavbar;
  let fixture: ComponentFixture<PolicyNavbar>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PolicyNavbar]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PolicyNavbar);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
