// #include <mutex>
// #include <vector>

// class DiningPhilosophers {
//     std::vector<std::mutex> forks = std::vector<std::mutex>(5);
// public:
//     void wantsToEat(int philosopher, 
//                     std::function<void()> pickLeftFork, 
//                     std::function<void()> pickRightFork, 
//                     std::function<void()> eat, 
//                     std::function<void()> putLeftFork, 
//                     std::function<void()> putRightFork) {

//         int left = philosopher;
//         int right = (philosopher + 1) % 5;

//         std::scoped_lock lock(forks[left], forks[right]);

//         pickLeftFork();
//         pickRightFork();
//         eat();
//         putLeftFork();
//         putRightFork();
//     }
// };

#include <mutex>
#include <vector>
#include <functional>

class DiningPhilosophers {
public:
    DiningPhilosophers() : forks(kNumPhilosophers) {}

    void wantsToEat(int philosopher_id,
                    std::function<void()> pick_left_fork,
                    std::function<void()> pick_right_fork,
                    std::function<void()> eat,
                    std::function<void()> put_left_fork,
                    std::function<void()> put_right_fork) {
        int left = philosopher_id;
        int right = (philosopher_id + 1) % kNumPhilosophers;

        if (philosopher_id % 2 == 0) {
            forks[left].lock();
            forks[right].lock();
            pick_left_fork();
            pick_right_fork();
        } else {
            forks[right].lock();
            forks[left].lock();
            pick_right_fork();
            pick_left_fork();
        }

        eat();

        if (philosopher_id % 2 == 0) {
            put_right_fork();
            put_left_fork();
            forks[right].unlock();
            forks[left].unlock();
        } else {
            put_left_fork();
            put_right_fork();
            forks[left].unlock();
            forks[right].unlock();
        }
    }

private:
    static constexpr int kNumPhilosophers = 5;
    std::vector<std::mutex> forks;
};


// https://en.cppreference.com/w/cpp/thread/scoped_lock.html
