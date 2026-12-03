import { Component} from '@angular/core';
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
   startDateTime="";
   duration=0;
   registrationDeadline= "";
   capacity= 0;
   trailId = "";

   message = "";
   loading = false;

  trails = [
      { id: 'PASTE-PINK-LAKE-UUID', name: 'Pink Lake Trail', difficulty: 'Beginner' },
      { id: 'PASTE-LAURIAULT-UUID', name: 'Lauriault Trail', difficulty: 'Intermediate' },
      { id: 'PASTE-KING-MOUNTAIN-UUID', name: 'King Mountain Trail', difficulty: 'Intermediate' },
      { id: 'PASTE-WOLF-TRAIL-UUID', name: 'Wolf Trail', difficulty: 'Expert' },
      { id: 'PASTE-LUSKVILLE-FALLS-UUID', name: 'Luskville Falls Trail', difficulty: 'Expert' },
      { id: 'PASTE-SKI-TRAIL-1-UUID', name: 'Ski Trail 1 (skiing only)', difficulty: 'Beginner' },
  ];

  createHike(): void{
    this.message = ""
    }



}
