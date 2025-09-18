import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DeletePolicy } from './delete-policy';

describe('DeletePolicy', () => {
  let component: DeletePolicy;
  let fixture: ComponentFixture<DeletePolicy>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DeletePolicy]
    })
    .compileComponents();

    fixture = TestBed.createComponent(DeletePolicy);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
