import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  imports: [FormsModule],
  selector: 'app-createhike',
  styleUrl: './createhike.css',
  templateUrl: './createhike.html',
})
export class CreateHike {
   title= "";
   description= "";
   trail= ""; // must convert to trailId
   startDateTime="";
   duration=0;
   registrationDeadline= "";
   capacity= 0;

   message = "";
   loading = false;

  createHike(): void{
    this.message = ""

    }

}
