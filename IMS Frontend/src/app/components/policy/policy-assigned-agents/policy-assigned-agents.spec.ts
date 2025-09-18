import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PolicyAssignedAgents } from './policy-assigned-agents';

describe('PolicyAssignedAgents', () => {
  let component: PolicyAssignedAgents;
  let fixture: ComponentFixture<PolicyAssignedAgents>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PolicyAssignedAgents]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PolicyAssignedAgents);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
