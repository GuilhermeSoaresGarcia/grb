package com.gamesreview.grb.config;

import com.gamesreview.grb.dto.*;
import com.gamesreview.grb.repository.PublisherRepository;
import com.gamesreview.grb.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@Profile("dev")
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
@Slf4j
public class DevDataSeeder implements CommandLineRunner {

    private final PublisherRepository publisherRepository;
    private final PublisherService publisherService;
    private final GenreService genreService;
    private final PlatformService platformService;
    private final PlayEnvironmentService playEnvironmentService;
    private final GameService gameService;
    private final ReviewService reviewService;

    @Override
    public void run(String... args) {
        if (publisherRepository.count() == 0) {
            log.info("Seeding development database with sample data...");

            // 1. Seed Publishers
            PublisherResponse nintendo = publisherService.createPublisher(new PublisherRequest("Nintendo"));
            PublisherResponse sandfall = publisherService.createPublisher(new PublisherRequest("Sandfall Interactive"));
            PublisherResponse capcom = publisherService.createPublisher(new PublisherRequest("Capcom"));

            // 2. Seed Genres
            GenreResponse actionAdventure = genreService.createGenre(new GenreRequest("Action-Adventure"));
            GenreResponse rpg = genreService.createGenre(new GenreRequest("RPG"));
            GenreResponse survivalHorror = genreService.createGenre(new GenreRequest("Survival Horror"));
            GenreResponse platformer = genreService.createGenre(new GenreRequest("Platformer"));

            // 3. Seed Platforms
            PlatformResponse n64 = platformService.createPlatform(new PlatformRequest("Nintendo 64"));
            PlatformResponse pc = platformService.createPlatform(new PlatformRequest("PC"));
            PlatformResponse ps5 = platformService.createPlatform(new PlatformRequest("PlayStation 5"));
            PlatformResponse snes = platformService.createPlatform(new PlatformRequest("Super Nintendo"));

            // 4. Seed PlayEnvironments
            PlayEnvironmentResponse shipOfHarkinian = playEnvironmentService.createPlayEnvironment(
                    new PlayEnvironmentRequest("Ship of Harkinian", "https://www.shipofharkinian.com")
            );
            PlayEnvironmentResponse ps5Native = playEnvironmentService.createPlayEnvironment(
                    new PlayEnvironmentRequest("PlayStation 5", null)
            );
            PlayEnvironmentResponse retroArch = playEnvironmentService.createPlayEnvironment(
                    new PlayEnvironmentRequest("RetroArch (bsnes)", "https://www.retroarch.com")
            );

            // 5. Seed Games
            GameResponse game1 = gameService.createGame(new GameRequest(
                    "The Legend of Zelda: Ocarina of Time",
                    1998,
                    nintendo.id(),
                    Set.of(actionAdventure.id()),
                    Set.of(n64.id()),
                    "https://example.com/oot.jpg"
            ));

            GameResponse game2 = gameService.createGame(new GameRequest(
                    "Clair Obscur: Expedition 33",
                    2025,
                    sandfall.id(),
                    Set.of(rpg.id()),
                    Set.of(pc.id(), ps5.id()),
                    "https://example.com/exp33.jpg"
            ));

            GameResponse game3 = gameService.createGame(new GameRequest(
                    "Resident Evil 4",
                    2005,
                    capcom.id(),
                    Set.of(survivalHorror.id(), actionAdventure.id()),
                    Set.of(n64.id(), ps5.id()), // or other original platform combo
                    "https://example.com/re4.jpg"
            ));

            // 6. Seed Reviews (2 published, 1 draft)
            reviewService.createReview(new ReviewRequest(
                    game1.id(),
                    "Timeless Masterpiece",
                    "A landmark adventure that defined 3D action games.",
                    "The Legend of Zelda: Ocarina of Time remains an absolute pinnacle of game design, offering brilliant dungeon progression and unforgettable atmosphere.",
                    10,
                    shipOfHarkinian.id(),
                    true
            ));

            reviewService.createReview(new ReviewRequest(
                    game2.id(),
                    "Breathtaking Turn-Based Ambition",
                    "An incredible debut combining reactive turn-based combat with stunning art direction.",
                    "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Integer ut lacinia nisl, vel imperdiet lectus. Nulla eu consequat lectus, eget laoreet lorem. Donec laoreet eu turpis ac vulputate. Mauris elementum facilisis dui sit amet efficitur. Sed in maximus quam, a aliquet erat. Mauris et ipsum et eros molestie laoreet eget nec erat. \n\n Aliquam congue, nisl a lacinia tempor, odio nibh bibendum ex, eu egestas sapien lectus a augue. Fusce sit amet ex ex. Morbi a ornare erat, vitae pellentesque tortor. Integer id leo vel sapien vehicula feugiat tristique ac ipsum. Pellentesque nec ligula quam. Morbi nisi orci, rutrum et sapien in, volutpat cursus mauris. In ut sem laoreet, malesuada urna ut, blandit dolor. In tellus arcu, sollicitudin a malesuada sit amet, luctus eget nulla. \n\n  Pellentesque suscipit quam in sapien lacinia, sit amet interdum libero feugiat. Morbi arcu mauris, malesuada in tortor sed, efficitur gravida felis. Maecenas fringilla vel justo eget lacinia. Integer dapibus arcu lacus, nec auctor orci congue sit amet. Integer egestas, urna vitae suscipit interdum, velit dui lacinia nibh, et volutpat eros odio vel dui. Quisque interdum tempus scelerisque. Duis ut mauris faucibus, tincidunt est gravida, pellentesque nisl. Cras porta eros id turpis lacinia, vel placerat dolor consequat. Donec et orci quis eros scelerisque semper in ac turpis. Vivamus tempus malesuada aliquet. \n\n Integer a lectus nisl. Fusce fringilla porta ultrices. Suspendisse non dolor vitae ipsum tristique consequat vitae at urna. Duis tempor felis sapien, eget fringilla metus viverra in. Lorem ipsum dolor sit amet, consectetur adipiscing elit. Duis consequat elit a neque faucibus pharetra. Nunc molestie ultrices aliquet. Sed vitae sem blandit, mattis dui ut, dictum mauris. Nam posuere pellentesque nisl, ac molestie ligula efficitur eu. Aenean sem est, blandit a egestas a, tempor sit amet nisi. Suspendisse sollicitudin porttitor augue nec scelerisque. Suspendisse purus neque, hendrerit eget porta vitae, sodales ut dui. \n\n Nulla sollicitudin consectetur elit lacinia tincidunt. Aliquam et ipsum sem. Fusce egestas ligula ac quam blandit laoreet. In rutrum, dui sed condimentum finibus, nulla ipsum fermentum erat, id porttitor mauris nunc vitae mi. Vestibulum congue pretium consequat. Aenean posuere eleifend eros, at gravida ante lobortis vitae. Phasellus vitae molestie velit. Integer quis tellus lacus. Quisque lobortis ultricies lobortis. Nam accumsan, neque sit amet vehicula placerat, justo nulla rhoncus sapien, et porta nisl nulla a orci. Fusce eget pulvinar justo, non condimentum lorem. Nullam at pellentesque velit, ac varius enim. \n\n Mauris maximus justo vel diam malesuada tempus. Morbi rhoncus orci non erat scelerisque tempus. Sed et tellus sapien. Vestibulum ornare pellentesque quam, sed fermentum magna hendrerit non. Integer id maximus tortor. Aliquam scelerisque eleifend sapien, ac facilisis orci rutrum a. Quisque fermentum quam id eros laoreet pellentesque. Nulla hendrerit diam a efficitur convallis. Fusce turpis purus, tincidunt eu sem eget, cursus fringilla dui. Morbi ullamcorper sem vitae leo luctus fermentum. Praesent non turpis in enim pretium commodo eu sollicitudin orci. Cras in velit non odio porttitor sollicitudin et quis orci. Donec lacus felis, fermentum eget eleifend sollicitudin, sollicitudin iaculis magna. Nam arcu mauris, volutpat nec libero at, scelerisque ullamcorper justo. Phasellus scelerisque purus nec dignissim imperdiet. Donec nec arcu euismod, sagittis sapien quis, dignissim justo. Mauris suscipit cursus urna, et sagittis sem consequat dignissim. Nullam aliquam mauris eu est vestibulum finibus et id massa. Interdum et malesuada fames ac ante ipsum primis in faucibus. Fusce suscipit accumsan odio. Ut viverra magna sapien, a lacinia lectus ornare a. Etiam semper dapibus elit, ut pellentesque erat volutpat sed. Aenean iaculis fringilla tellus, in interdum libero imperdiet maximus. Aenean auctor lectus id libero placerat tempus. Praesent sed mauris odio. Integer cursus congue nibh quis malesuada. \n\n Quisque accumsan massa a ultricies sollicitudin. Curabitur feugiat vitae erat et sollicitudin. Vestibulum faucibus maximus lectus sit amet accumsan. Etiam ultricies ex id iaculis porttitor. Aenean consectetur vehicula metus, at condimentum enim volutpat vel. Proin nec interdum eros. Maecenas efficitur quam eget laoreet commodo. Proin sed quam erat. In ut eros at nisl euismod maximus. Phasellus vulputate tellus quis ligula maximus, vel volutpat justo ornare. Class aptent taciti sociosqu ad litora torquent per conubia nostra, per inceptos himenaeos. Sed fringilla lacinia magna, sed tristique felis fermentum sed. Aenean eget auctor sem. Suspendisse leo sapien, posuere quis vulputate id, tristique a nunc. Quisque ultricies turpis augue, at finibus risus blandit ac. Phasellus viverra libero lacus, at vulputate urna sollicitudin in. Nunc ut lorem purus. Nunc a pretium arcu, mattis pellentesque velit. Vestibulum at eros arcu. Donec ut purus neque. Donec gravida purus ac felis posuere mollis et condimentum nunc. Nulla dignissim elementum augue vel pretium. Suspendisse et consequat libero. Sed diam leo, lobortis sit amet imperdiet hendrerit, viverra id libero. Nulla a nisl dolor. Aenean ut metus venenatis, bibendum metus nec, pulvinar mauris. \n\n In ex elit, dapibus ut vestibulum vitae, viverra non quam. Cras eu magna id neque consequat consectetur a non arcu. Mauris nisi justo, ornare vitae fringilla et, consequat et purus. Pellentesque tempor, dui sed tristique dapibus, lectus enim iaculis eros, at venenatis erat nibh eget leo. Curabitur non lorem ut lacus congue convallis vitae non tortor. Praesent egestas elementum felis, et sollicitudin nulla condimentum ac. Aenean dapibus, risus sed consectetur tempus, ex felis viverra tellus, suscipit feugiat leo turpis in ipsum. Quisque rutrum ex nisi, interdum suscipit erat ornare nec. \n\n Integer scelerisque mattis eleifend. Donec ac aliquam mauris, egestas elementum est. Praesent condimentum feugiat congue. Quisque quam enim, congue non massa vitae, semper lacinia eros. Pellentesque eget lacus erat. Nam euismod sem sit amet ligula malesuada malesuada. Pellentesque at urna arcu. Ut gravida velit vel risus semper, vestibulum iaculis turpis scelerisque. Proin in sodales ex. Aenean gravida tempor odio quis pellentesque. Morbi faucibus mauris sed massa tincidunt, ac sodales urna rhoncus. Vestibulum ac fermentum dolor, vulputate tristique nulla. Vestibulum ante ipsum primis in faucibus orci luctus et ultrices posuere cubilia curae. Proin volutpat sapien magna, quis aliquam nisi consectetur nec. \n\n Proin consequat sem id neque iaculis accumsan. Fusce a tortor a dolor maximus tristique. Suspendisse eu lectus sapien. Nunc in lacinia quam. Praesent pellentesque felis semper, sagittis odio id, pellentesque sem. Aliquam.",
                    9,
                    ps5Native.id(),
                    true
            ));

            reviewService.createReview(new ReviewRequest(
                    game3.id(),
                    "Draft Review: Replaying on RetroArch",
                    "Initial thoughts revisiting the classic survival horror classic.",
                    "Checking out graphical filters and controls. Will expand on performance notes once finished.",
                    8,
                    retroArch.id(),
                    false
            ));

            log.info("Development database seeding completed successfully!");
        } else {
            log.info("Development database already seeded. Skipping data seeder.");
        }
    }
}
