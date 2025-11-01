package com.sonyericsson.ui3d.core.adt;

import com.sonyericsson.ui3d.core.node.Node;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/* loaded from: classes.dex */
public class WorkingQueue {
    private BlockingQueue<WorkTask> mWorkQueue = new LinkedBlockingQueue();
    private Worker mWorker;

    public void start() {
        start(1);
    }

    public void start(int threadPriority) {
        if (this.mWorkQueue != null) {
            this.mWorker = new Worker(this.mWorkQueue);
            this.mWorker.setPriority(threadPriority);
            this.mWorker.start();
        }
    }

    public void destroy() {
        if (this.mWorker != null) {
            this.mWorker.destroyQueue();
            this.mWorker = null;
            this.mWorkQueue = null;
        }
    }

    public void abortAllWork() {
        if (this.mWorker != null) {
            this.mWorkQueue.clear();
        }
    }

    public void addWork(WorkTask task) {
        if (this.mWorker != null) {
            removeWork(task.mOwner);
            this.mWorkQueue.add(task);
        }
    }

    private void removeWork(Node owner) {
        if (owner != null) {
            for (WorkTask task : this.mWorkQueue) {
                if (task.mOwner != null && task.mOwner.equals(owner)) {
                    this.mWorkQueue.remove(task);
                    return;
                }
            }
        }
    }

    public boolean workExistsForNode(Node node) {
        if (this.mWorker != null && node != null) {
            for (WorkTask task : this.mWorkQueue) {
                if (task != null && task.mOwner != null && task.mOwner.equals(node)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static class Worker extends Thread {
        private boolean mIsQueueDestroyed = false;
        private final BlockingQueue<WorkTask> queue;

        public Worker(BlockingQueue<WorkTask> q) {
            this.queue = q;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public synchronized void setQueueDestroyed(boolean isQueueDestroyed) {
            this.mIsQueueDestroyed = isQueueDestroyed;
        }

        private synchronized boolean isQueueDestroyed() {
            return this.mIsQueueDestroyed;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            while (!isQueueDestroyed()) {
                try {
                    consume(this.queue.take());
                } catch (InterruptedException e) {
                    return;
                }
            }
        }

        void consume(WorkTask task) {
            task.execute();
        }

        void destroyQueue() {
            setQueueDestroyed(true);
            this.queue.add(new WorkTask(null) { // from class: com.sonyericsson.ui3d.core.adt.WorkingQueue.Worker.1
                @Override // com.sonyericsson.ui3d.core.adt.WorkTask
                public void execute() {
                    Worker.this.setQueueDestroyed(true);
                }
            });
        }
    }
}
