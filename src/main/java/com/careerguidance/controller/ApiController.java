package com.careerguidance.controller;
import com.careerguidance.model.*;
import com.careerguidance.repo.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.util.stream.Collectors;

@RestController @RequestMapping("/api")
public class ApiController {
    private final UserRepo users; private final CategoryRepo cats; private final CareerRepo careers;
    private final CourseRepo courses; private final SavedCareerRepo saved; private final AppointmentRepo appts; private final AnnouncementRepo anns;
    private final BCryptPasswordEncoder enc = new BCryptPasswordEncoder();
    public ApiController(UserRepo u, CategoryRepo c, CareerRepo ca, CourseRepo co, SavedCareerRepo s, AppointmentRepo a, AnnouncementRepo an){
        users=u; cats=c; careers=ca; courses=co; saved=s; appts=a; anns=an;
    }
    public record AuthReq(String name,String username,String email,String password){}
    public record SaveReq(Long careerId){}

    User current(HttpSession s){ Object id=s.getAttribute("userId"); if(id==null) return null; return users.findById((Long)id).orElse(null); }
    User requireAdmin(HttpSession s){ User u=current(s); if(u==null||!"ADMIN".equals(u.role)) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Admin only"); return u; }
    User requireLogin(HttpSession s){ User u=current(s); if(u==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Login required"); return u; }

    @PostMapping("/auth/register") public User register(@RequestBody AuthReq r, HttpSession s){
        if(users.existsByUsername(r.username())||users.existsByEmail(r.email())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Username/email exists");
        User u=new User(); u.name=r.name(); u.username=r.username(); u.email=r.email(); u.password=enc.encode(r.password()); u.role="STUDENT";
        u=users.save(u); s.setAttribute("userId",u.id); return u;
    }
    @PostMapping("/auth/login") public User login(@RequestBody AuthReq r, HttpSession s){
        String id = r.username()!=null&&!r.username().isBlank()?r.username():r.email();
        if(id==null||r.password()==null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Missing credentials");
        User u=users.findByUsernameOrEmail(id,id).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid login"));
        if(!enc.matches(r.password(),u.password)) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid login");
        s.setAttribute("userId",u.id); return u;
    }
    @PostMapping("/auth/logout") public Map<String,String> logout(HttpSession s){ s.invalidate(); return Map.of("ok","logged out"); }
    @GetMapping("/auth/me") public User me(HttpSession s){ User u=current(s); if(u==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Not logged in"); return u; }

    @GetMapping("/categories") public List<Category> categories(){ return cats.findAll(); }

    @GetMapping("/careers") public List<Career> careers(@RequestParam(required=false) Long categoryId, @RequestParam(required=false) String q){
        String needle=q==null?"":q.toLowerCase();
        return careers.findAll().stream()
            .filter(c->categoryId==null||categoryId.equals(c.categoryId))
            .filter(c->needle.isBlank()||(c.title+" "+c.description+" "+c.skills+" "+c.categoryName).toLowerCase().contains(needle))
            .collect(Collectors.toList());
    }
    @GetMapping("/careers/{id}") public Career career(@PathVariable Long id){ return careers.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Career not found")); }
    @PostMapping("/careers") public Career addCareer(@RequestBody Career c, HttpSession s){ requireAdmin(s); if(c.categoryId!=null) cats.findById(c.categoryId).ifPresent(cat->c.categoryName=cat.name); return careers.save(c); }
    @PutMapping("/careers/{id}") public Career editCareer(@PathVariable Long id,@RequestBody Career c, HttpSession s){ requireAdmin(s); c.id=id; if(c.categoryId!=null) cats.findById(c.categoryId).ifPresent(cat->c.categoryName=cat.name); return careers.save(c); }
    @DeleteMapping("/careers/{id}") public void delCareer(@PathVariable Long id, HttpSession s){ requireAdmin(s); careers.deleteById(id); }

    @GetMapping("/courses") public List<Course> courses(@RequestParam(required=false) Long careerId){
        return courses.findAll().stream().filter(c->careerId==null||careerId.equals(c.careerId)).collect(Collectors.toList());
    }
    @PostMapping("/courses") public Course addCourse(@RequestBody Course c, HttpSession s){ requireAdmin(s); return courses.save(c); }
    @PutMapping("/courses/{id}") public Course editCourse(@PathVariable Long id,@RequestBody Course c, HttpSession s){ requireAdmin(s); c.id=id; return courses.save(c); }
    @DeleteMapping("/courses/{id}") public void delCourse(@PathVariable Long id, HttpSession s){ requireAdmin(s); courses.deleteById(id); }

    @GetMapping("/announcements") public List<Announcement> announcements(){ return anns.findAll(); }
    @PostMapping("/announcements") public Announcement addAnn(@RequestBody Announcement a, HttpSession s){ requireAdmin(s); return anns.save(a); }
    @PutMapping("/announcements/{id}") public Announcement editAnn(@PathVariable Long id,@RequestBody Announcement a, HttpSession s){ requireAdmin(s); a.id=id; return anns.save(a); }
    @DeleteMapping("/announcements/{id}") public void delAnn(@PathVariable Long id, HttpSession s){ requireAdmin(s); anns.deleteById(id); }

    @PostMapping("/saved") public Map<String,String> saveCareer(@RequestBody SaveReq r, HttpSession s){
        User u=requireLogin(s);
        if(saved.findByUserId(u.id).stream().noneMatch(x->x.careerId.equals(r.careerId()))){ SavedCareer sc=new SavedCareer(); sc.userId=u.id; sc.careerId=r.careerId(); saved.save(sc); }
        return Map.of("ok","saved");
    }
    @GetMapping("/saved") public List<Career> mySaved(HttpSession s){
        User u=requireLogin(s);
        return saved.findByUserId(u.id).stream().map(x->careers.findById(x.careerId).orElse(null)).filter(Objects::nonNull).collect(Collectors.toList());
    }
    @DeleteMapping("/saved/{careerId}") public void unsave(@PathVariable Long careerId, HttpSession s){ User u=requireLogin(s); saved.deleteByUserIdAndCareerId(u.id,careerId); }

    @PostMapping("/appointments") public Appointment book(@RequestBody Appointment a, HttpSession s){ User u=current(s); a.userId=u==null?null:u.id; a.status="PENDING"; return appts.save(a); }
    @GetMapping("/appointments") public List<Appointment> appts(HttpSession s){ requireAdmin(s); return appts.findAll(); }
}
