import { ComponentFixture, TestBed } from '@angular/core/testing';
import { RegisterHiker } from './register-hiker';

describe('RegisterHiker', () => {
  let component: RegisterHiker;
  let fixture: ComponentFixture<RegisterHiker>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RegisterHiker],
    }).compileComponents();

    fixture = TestBed.createComponent(RegisterHiker);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
