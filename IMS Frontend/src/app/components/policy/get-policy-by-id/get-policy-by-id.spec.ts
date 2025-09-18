import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GetPolicyById } from './get-policy-by-id';

describe('GetPolicyById', () => {
  let component: GetPolicyById;
  let fixture: ComponentFixture<GetPolicyById>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GetPolicyById]
    })
    .compileComponents();

    fixture = TestBed.createComponent(GetPolicyById);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
