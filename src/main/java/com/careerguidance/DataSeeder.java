package com.careerguidance;
import com.careerguidance.model.*;
import com.careerguidance.repo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class DataSeeder implements CommandLineRunner {
    private final CategoryRepo cats; private final CareerRepo careers; private final CourseRepo courses;
    private final AnnouncementRepo anns; private final UserRepo users;
    private final BCryptPasswordEncoder enc = new BCryptPasswordEncoder();
    public DataSeeder(CategoryRepo c, CareerRepo ca, CourseRepo co, AnnouncementRepo a, UserRepo u){cats=c;careers=ca;courses=co;anns=a;users=u;}

    Category cat(String n,String d){ Category c=new Category(); c.name=n; c.description=d; return cats.save(c); }
    Career car(Category cat,String t,String d,String sk,String q,String tr,String sal){
        Career c=new Career(); c.categoryId=cat.id; c.categoryName=cat.name; c.title=t; c.description=d; c.skills=sk; c.qualifications=q; c.trainingRoutes=tr; c.salaryOutlook=sal; return careers.save(c);
    }
    void cour(String n,String p,String dur,Career c,String d){ Course x=new Course(); x.name=n; x.provider=p; x.duration=dur; x.careerId=c.id; x.description=d; courses.save(x); }
    void usr(String name,String un,String em,String pw,String role){ if(users.findByUsername(un).isEmpty()){ User u=new User(); u.name=name;u.username=un;u.email=em;u.password=enc.encode(pw);u.role=role; users.save(u);} }

    public void run(String... args){
        if(cats.count()>0) return;
        Category tech=cat("Technology & Engineering","Software, data, networks and building things with technology.");
        Category health=cat("Healthcare","Care for people, prevent and treat illness.");
        Category biz=cat("Business & Finance","Run organisations, markets and money.");
        Category creative=cat("Creative Arts","Design, media, content and visual storytelling.");
        Category edu=cat("Education","Teaching, training and guiding learners.");

        List<Career> cs=new ArrayList<>();
        cs.add(car(tech,"Software Developer","Designs, builds and maintains applications and websites.","Java, Python, problem solving, Git, databases","BSc Computer Science or equivalent","Degree or coding bootcamp, then portfolio projects and internships","High demand; grows with experience"));
        cs.add(car(tech,"Data Analyst","Turns data into reports and insights that guide decisions.","SQL, Excel, Python, statistics, storytelling with data","BSc in Statistics, CS, Maths or related","Degree plus SQL/Python projects and dashboard portfolio","High demand across industries"));
        cs.add(car(tech,"Robotics Engineer","Builds robots and automated systems combining mechanics, electronics and code.","Mechanics, electronics, C++/Python, control systems","BEng in Robotics, Mechatronics or EE","Engineering degree plus hands-on robotics projects","Growing in manufacturing and automation"));
        cs.add(car(health,"Doctor","Diagnoses and treats illness and promotes health.","Empathy, biology, critical thinking, communication","MBBS / medical degree + licensing","Medical school, internship, specialisation","Stable, respected, long training"));
        cs.add(car(health,"Nurse","Provides patient care and supports treatment and recovery.","Patient care, empathy, organisation, health basics","BSc Nursing or GNM","Nursing degree/diploma plus clinical placement","Always in demand in hospitals"));
        cs.add(car(health,"Physiotherapist","Helps people restore movement and manage pain through therapy and exercise.","Anatomy, exercise therapy, empathy","BPT physiotherapy degree","Degree plus clinical practice","Growing with ageing population"));
        cs.add(car(biz,"Business Analyst","Bridges business needs and technology to improve processes.","SQL, requirements analysis, Excel, communication","BBA/BCom/BSc with analytics skills","Degree plus tools training and domain projects","Strong demand in IT and finance"));
        cs.add(car(biz,"Marketing Manager","Plans campaigns that attract and retain customers.","Social media, content, analytics, creativity","BBA/MBA in Marketing or related","Degree plus digital marketing practice and portfolio","Good growth, especially digital"));
        cs.add(car(biz,"Accountant","Records, reports and manages money and compliance for organisations.","Accounting, Tally/Excel, attention to detail, tax basics","BCom + CA/CS pathway if desired","Degree, articleship/internship, professional exams","Stable demand in every sector"));
        cs.add(car(creative,"Graphic Designer","Creates visual designs for brands, print and digital media.","Photoshop, Illustrator/Figma, typography, colour theory","B.Des / diploma or strong portfolio","Design course plus portfolio of real projects","Freelance and agency opportunities"));
        cs.add(car(creative,"UX Designer","Designs easy, enjoyable app and website experiences.","User research, Figma, wireframing, empathy","B.Des / HCI or UX certificate","UX course plus case-study portfolio","High demand in tech product teams"));
        cs.add(car(creative,"Video Editor / Content Creator","Edits videos and creates engaging content for audiences and brands.","Premiere/DaVinci, storytelling, sound basics","Portfolio route; media degree helpful","Practice projects, channel/freelance work","Fast-growing creator economy"));
        cs.add(car(edu,"School Teacher","Teaches subjects and supports learning in schools.","Subject knowledge, communication, patience, classroom management","BSc + B.Ed (with TET/CTET as applicable)","Degree, B.Ed, teaching practice","Stable government and private demand"));
        cs.add(car(edu,"Career Counsellor","Guides students to choose courses and careers fitting their interests.","Counselling, psychometrics, labour-market knowledge","Psychology/Education degree + counselling training","Degree plus supervised counselling practice","Growing need in schools"));
        cs.add(car(edu,"Curriculum Developer","Designs learning programmes, materials and assessments.","Instructional design, writing, subject expertise","Education degree + B.Ed","Teaching experience plus curriculum training","EdTech and publishing demand"));

        cour("BSc Computer Science","University","3-4 years",cs.get(0),"Foundation degree for software development.");
        cour("Full-Stack Web Development Bootcamp","Online Bootcamp","6 months",cs.get(0),"Practical web development with portfolio projects.");
        cour("BSc Data Science","University","3 years",cs.get(1),"Statistics, programming and machine learning foundations.");
        cour("MBBS","Medical College","5.5 years",cs.get(3),"Medical degree leading to licensed doctor.");
        cour("BSc Nursing","Nursing College","4 years",cs.get(4),"Nursing degree with clinical training.");
        cour("Bachelor of Physiotherapy (BPT)","Health University","4.5 years",cs.get(5),"Physiotherapy degree with clinical practice.");
        cour("MBA in Business Analytics","Business School","2 years",cs.get(6),"Business plus analytics for analyst roles.");
        cour("B.Des Graphic Design","Design Institute","4 years",cs.get(9),"Visual design degree with portfolio.");
        cour("UX Design Professional Certificate","Online","3-6 months",cs.get(10),"Practical UX certificate with case studies.");
        cour("B.Ed","Education University","2 years",cs.get(12),"Professional teaching qualification after graduation.");

        Announcement a1=new Announcement(); a1.title="Career Counselling Week"; a1.message="Book a free counsellor appointment this week from the Appointments section."; anns.save(a1);
        Announcement a2=new Announcement(); a2.title="New Courses Added"; a2.message="10 related courses are now listed under career details. Explore them from any career page."; anns.save(a2);

        usr("Administrator","admin","admin@portal.local","admin123","ADMIN");
        usr("Demo Student","student","student@portal.local","student123","STUDENT");
    }
}
