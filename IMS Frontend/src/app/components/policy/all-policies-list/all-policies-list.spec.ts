import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AllPoliciesList } from './all-policies-list';

describe('AllPolicesList', () => {
  let component: AllPoliciesList;
  let fixture: ComponentFixture<AllPoliciesList>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AllPoliciesList]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AllPoliciesList);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
