import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MySignUps } from './my-sign-ups';
import { provideRouter } from '@angular/router';

describe('MySignUps', () => {
  let component: MySignUps;
  let fixture: ComponentFixture<MySignUps>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MySignUps],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(MySignUps);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
