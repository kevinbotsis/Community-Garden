/**
 * @author Sahil Bachu
 */
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map, switchMap, tap } from 'rxjs/operators';
import { User } from '../models/user.model';
import { CookieService } from 'ngx-cookie-service';
import { Router } from '@angular/router';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private static authCookieName = "ApiSessionKey";
  private static apiUrl = 'http://localhost:8080';

  private getAuthCookie(): AuthCookieData | undefined {
    const raw = this.cookies.get(AuthService.authCookieName);
    if (!raw) {
      return undefined;
    }
    try {
      return JSON.parse(raw);
    } catch {
      return undefined;
    }
  }

  constructor(
    private http: HttpClient,
    private cookies: CookieService,
    private router: Router
  ) { }

  createUser(username: string, password: string): Observable<User> {
    return this.http.post<User>(`${AuthService.apiUrl}/users`, {
      id: '0',
      name: username,
      username,
      password
    });
  }

  login(username: string, password: string, totpCode: number | null): Observable<User> {
    return this.http.post(`${AuthService.apiUrl}/users/authenicate`, { username, password, totpCode }, { responseType: 'text' }).pipe(
      switchMap((sessionKey) =>
        this.http.get<User[]>(`${AuthService.apiUrl}/users`, {
          headers: {
            'Session-Key': sessionKey
          }
        }).pipe(
          map((users) => {
            const currentUser = users.find((user) => user.username === username);

            if (!currentUser) {
              throw new Error('User not found.');
            }

            return new AuthCookieData(sessionKey, currentUser);
          })
        )
      ),
      tap((toSave: AuthCookieData) => {
        this.cookies.set(AuthService.authCookieName, JSON.stringify(toSave));
      }),
      map(({ user }) => user)
    );
  }

  logout(): void {
    this.cookies.delete(AuthService.authCookieName);
  }

  getUser(): User | null {
    return this.getAuthCookie()?.user ?? null;
  }

  getUsername(): string | null {
    return this.getAuthCookie()?.user.username ?? null;
  }

  getUserId(): string | null {
    return this.getAuthCookie()?.user.id ?? null;
  }

  getSessionKey(): string | null {
    return this.getAuthCookie()?.sessionKey ?? null;
  }

  validating: boolean = false;
  isLoggedIn(): boolean {
    // Make a call to /validate-key?key= to test if the key is valid.
    // This request technically finalizes after we need an answer, so
    // we default to returning the existing cookie, stale or not, and
    // once we get a response we decide to reroute if necessary.

    if (this.getAuthCookie() == undefined) return false;
    else if (this.validating) return true;  // Already doing a request, don't do another.
    else {
      this.validating = true;
      var cookie = this.getAuthCookie();
      this.http.get(`${AuthService.apiUrl}/users/validate-key?key=${cookie!.sessionKey}`).subscribe({
        next: () => {                       // Passed the test, we're good.
          console.log("we're good.")
        },
        error: () => {                      // Some error, probably session key expired.
          console.log(AuthService.shallNotPass);
          this.logout();
          this.router.navigate(["/login"]);
          this.validating = false;
        }
      });
      return true; // Assume true for now.
    }
  }

  isAdmin(): boolean {
    return this.getAuthCookie()?.user.username === 'ADMIN';
  }

  updateUser(user: User): Observable<User> {
    return this.http.put<User>(`${AuthService.apiUrl}/users`, user, {
      headers: {
        'Session-Key': this.getSessionKey() || ''
      }
    }).pipe(
      tap((updatedUser) => {
        this.refreshUser(updatedUser);
      })
    );
  }

  startTotp(): Observable<string> {
    return this.http.post<string>(`${AuthService.apiUrl}/users/totp/start`, null, {
      responseType: 'text' as 'json',
      headers: {
        'Session-Key': this.getSessionKey() || ''
      }
    });
  }
  finishTotp(code: number): Observable<void> {
    return this.http.post(`${AuthService.apiUrl}/users/totp/finish?code=${code}`, null, {
      responseType: 'text' as 'json',
      headers: {
        'Session-Key': this.getSessionKey() || ''
      }
    }).pipe(map(() => void 0));
  }
  hasTotp(): Observable<boolean> {
    return this.http.get<string>(`${AuthService.apiUrl}/users/totp`, {
      responseType: 'text' as 'json',
      headers: {
        'Session-Key': this.getSessionKey() || ''
      }
    }).pipe(map(body => body == "true"));
  }
  cancelTotp(): Observable<void> {
    return this.http.post(`${AuthService.apiUrl}/users/totp/cancel`, null, {
      responseType: 'text' as 'json',
      headers: {
        'Session-Key': this.getSessionKey() || ''
      }
    }).pipe(map(() => void 0));
  }
  removeTotp(): Observable<void> {
    return this.http.delete(`${AuthService.apiUrl}/users/totp`, {
      responseType: 'text' as 'json',
      headers: {
        'Session-Key': this.getSessionKey() || ''
      }
    }).pipe(map(() => void 0));
  }

  private refreshUser(user: User): void {
    const cookie = this.getAuthCookie();
    if (cookie) {
      cookie.user = user;
      this.cookies.set(AuthService.authCookieName, JSON.stringify(cookie));
    }
  }

  private static shallNotPass = `
                   --------------.                      
              --------------------                    
           .------------------------                  
          ---- -----------------------.               
          -- --. --- ---. -- --- ..  --               
          ---  .---- ---  --  -- .-- .-               
         ------  --- --- .--  --  -----  .            
         --. --  --+ ---  +-  -+  +--.--+-##..        
         ----+------------  ----...-+######++#.-      
           ---------++++-+++++++--+#           +.     
             ---- ...  ++++++++-++    ...........-+   
         ....  +-.----.-++++++-+  .......... ....- #+ 
        .------ .--++++--++++-#-  ..----....-------+- 
        .--++++ --++++++#    ##. .-+####++-#+###+-.-++
        --++++- +++++++-... +##..#++++###+-####+###-##
        --++++  --++++#++---.#+ -.##+++++..-+#####++##
....---------+ +------#+++++-#. .-....--....---###+.##
.-++++++-----+ +-+++-+##+++++#. ---..--.-++++---.--+. 
--++++.+---+++-+++++++#####++...-+---+-#######++--++- 
+++++#++-+++++#+++++++#+----#-..--.--..--+++----++++  
.---+.++++++++#+++++++#++---#+-.-----+++##++#+++++++  
----+#+--...-++-.-.--+#++++-###...-+##--++++-####+++- 
-++++#+------++------++++++-###+--++-+++######++++++ #
+-+++#++-----++------#++-+++###.+-#+-----+++-+++##+#  
.-..-#+++-+++##++++++#-.....###-++##++++####++++####- 
-----##++-+++##+++++##+-----###--+++#############+   #
---.-##-.----..-++++##++--+---##----+###########++##  
----.....----.------..##++-+####--+############+#+####
........-++-----++---....-+-#####++###########++++++##
..--.-----+-----+-----------########+########++#+#++##
..----------+-+-+-----------########+        +++++++##
...---------+++++----+++++--#######         ..----####
-.----++++++++++-+++++++--.-##### ...........---######
....-++++++++++++++++--..--.-##....-......--+--#######
.---.--------++++--....-...++#.....-.-----+--#########
.-------------------.--....-+-......+++++#++##########
-----------.-----.-+----..-----------+##+#############
--------.----...-.--------..-++-++++##################
.---------.--..........--....--+#+####################
  `;
}

class AuthCookieData {
  public sessionKey: string;
  public user: User;

  public constructor(sessionKey: string, user: User) {
    this.sessionKey = sessionKey;
    this.user = user;
  }
}
