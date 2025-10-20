import { ChangeDetectorRef, Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import Task, { TaskData, PageResponse, Category, Subcategory } from '../service/data/task-data';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import TaskInfo from '../service/data/task-data';

@Component({
  selector: 'app-list-task',
  standalone: true,
  imports: [CommonModule,
    FormsModule
  ],
  templateUrl: './list-task.html',
  styleUrls: ['./list-task.css']
})
export class ListTask implements OnInit {
  tasks = signal<TaskInfo[]>([]);
  page = signal(0);
  size = signal(10);
  totalPages = signal(0);
  deleteMsg = signal('');
  totalElements = signal(0);
  selectedTaskIds: number[] = [];
  // Dropdown open flag
  statusDropdownOpen = false;

  // All statuses from your enum (adjust as needed)
  allStatuses: string[] = ['TODO', 'IN_PROGRESS', 'IN_REVIEW', 'BLOCKED', 'COMPLETED', 'CANCELLED'];

  // Selected statuses filter


  jumpPageInput: number | null = null;

  filterCategoryId: number | null = null;
  filterSubcategoryId: number | null = null;
  filterSubcategoryIds: number[] = [];
  filterStatusIds: string[] = [];
  categories: Category[] = [];
  subcategories: Subcategory[] = [];

  filteredTasks: TaskInfo[] = [];
  subcatDropdownOpen = false;
  filterTitle: string = '';


  constructor(private taskData: TaskData,
    private cd: ChangeDetectorRef,
    private router: Router) { }

  ngOnInit(): void {
    this.loadCategories();
    this.fetchTask();
  }

  fetchTask(): void {
    const p = this.page();
    const s = this.size();

    this.taskData.getTasks(p, s).subscribe({
      next: (resp: PageResponse<Task>) => {
        const mapped = (resp.content ?? []).map(c => ({
          ...c,
          createdAt: new Date((c as any).created_at || c.createdAt),
          updatedAt: new Date((c as any).updated_at || c.updatedAt),
          dueDate: new Date((c as any).due_date || c.dueDate),
        }));

        this.tasks.set(mapped);
        this.page.set(resp.number ?? 0);
        this.totalPages.set(resp.totalPages ?? 0);
        this.totalElements.set(resp.totalElements ?? 0);
        this.cd.detectChanges();
      },
      error: err => {
        console.error('Error loading paged tasks:', err);
      }
    });
  }

  nextPage(): void {
    if (this.page() + 1 < this.totalPages()) {
      this.page.set(this.page() + 1);
      this.fetchTask();
    }
  }

  prevPage(): void {
    if (this.page() > 0) {
      this.page.set(this.page() - 1);
      this.fetchTask();
    }
  }

  changePageSize(event: Event): void {
    const select = event.target as HTMLSelectElement;
    const newSize = Number(select.value);
    this.size.set(newSize);
    this.page.set(0); // reset to first page when size changes
    this.fetchTask();
  }

  jumpToPage(): void {
    if (
      this.jumpPageInput !== null &&
      this.jumpPageInput >= 1 &&
      this.jumpPageInput <= this.totalPages()
    ) {
      this.page.set(this.jumpPageInput - 1);
      this.fetchTask();
      this.jumpPageInput = null; // clear input after jump
    }
  }

  toggleTaskSelection(taskId: number, event: Event) {
    const isChecked = (event.target as HTMLInputElement).checked;
    if (isChecked) {
      this.selectedTaskIds.push(taskId);
    } else {
      this.selectedTaskIds = this.selectedTaskIds.filter(id => id !== taskId);
    }
  }
  toggleSelectAll(event: Event) {
    const isChecked = (event.target as HTMLInputElement).checked;
    if (isChecked) {
      this.selectedTaskIds = this.tasks().map(task => task.taskId);
    } else {
      this.selectedTaskIds = [];
    }
  }

  // Check if all are selected
  isAllSelected(): boolean {
    const taskIds = this.tasks().map(task => task.taskId);
    return taskIds.length > 0 && taskIds.every(id => this.selectedTaskIds.includes(id));
  }

  // Delete selected tasks
  deleteSelectedTasks() {
    const selectedTasks = this.tasks().filter(task =>
      this.selectedTaskIds.includes(task.taskId)
    );

    // Extract titles
    const taskTitles = selectedTasks.map(task => `• ${task.title}`).join('\n');

    const confirmMessage = `Are you sure you want to delete the following task(s)?\n\n${taskTitles}`;

    if (confirm(confirmMessage)) {
      this.selectedTaskIds.forEach(taskId => {
        const task = this.tasks().find(t => t.taskId === taskId);
        if (task) {
          this.deleteTask(task.taskId, task.createdUserId);
        }
      });
      this.selectedTaskIds = [];
    }
    this.fetchTask();
  }
  deleteTask(taskId: number, createdUserId: number): void {
    this.taskData.deleteTask(taskId, createdUserId).subscribe({
      next: () => {
        this.tasks.set(
          this.tasks().filter((task: Task) => task.taskId !== taskId)
        );
        this.deleteMsg.set(`Delete of task ${taskId} successful`);
        setTimeout(() => this.deleteMsg.set(''), 3000);
        this.cd.detectChanges();
      },
      error: error => {
        console.error('Error deleting task:', error);
      }
    });
  }

  updateTask(id: number) {
    this.router.navigate(['task', id])

  }

  // Navigate to the task form page
  createNewTask(): void {
    console.log('')
    this.router.navigate(['createtask', 'test'])
  }


  // Helper to generate page numbers array [0, 1, 2, ..., totalPages-1]
  get pageNumbers(): number[] {
    return Array(this.totalPages()).fill(0).map((_, i) => i);
  }

  goToPage(p: number): void {
    if (p >= 0 && p < this.totalPages()) {
      this.page.set(p);
      this.fetchTask();
    }
  }
  isJumpPageValid(): boolean {
    return (
      this.jumpPageInput !== null &&
      this.jumpPageInput >= 1 &&
      this.jumpPageInput <= this.totalPages()
    );
  }
  loadCategories() {
    this.taskData.getCategoriesWithSubcategories().subscribe({
      next: (data) => {
        this.categories = data;
        this.subcategories = [];
        this.filterStatusIds = [];
      },
      error: (err) => {
        console.error('Error loading categories', err);
      }
    });
  }
  // multiple selected subcategory IDs

  dropdownOpen = false;

  toggleDropdown(): void {
    this.dropdownOpen = !this.dropdownOpen;
  }

  getSelectedSubcategoriesLabel(): string {
    const selected = this.subcategories.filter(subcat =>
      this.filterSubcategoryIds.includes(subcat.subcategoryId)
    );
    return selected.map(s => s.name).join(', ');
  }


  onFilterCategoryChange(): void {
    this.filterSubcategoryIds = []; // Reset subcategory filters when category changes

    if (this.filterCategoryId != null) {
      // Update subcategories list based on selected category
      const selectedCat = this.categories.find(c => c.categoryId === this.filterCategoryId);
      this.subcategories = selectedCat ? selectedCat.subcategories : [];

      // Fetch all tasks for the selected category
      if(this.filterStatusIds !=null) {
this.applyFilters()
      } else {
this.fetchTasksByCategory(this.filterCategoryId);
      }
      

    } else {
      this.subcategories = [];
      this.fetchTask();  // No category filter, fetch all tasks
    }
  }

  onSubcategoryToggle(subcatId: number, checked: boolean): void {
    if (checked) {
      this.filterSubcategoryIds.push(subcatId);
    } else {
      this.filterSubcategoryIds = this.filterSubcategoryIds.filter(id => id !== subcatId);
    }
    this.applyFilters();
  }

  /*applyFilters(): void {
    const statuses = this.filterStatusIds;
    if (this.filterCategoryId == null) {
      // No category selected: fetch all tasks
      this.fetchTask();
    } else {if (this.filterSubcategoryIds.length > 0 && this.filterStatusIds.length > 0) {
      // Fetch tasks filtered by category AND selected subcategories
      console.log(this.filterSubcategoryIds)
      this.fetchTasksByCategoryAndSubcategories(this.filterCategoryId, this.filterSubcategoryIds);
    } else if (this.filterSubcategoryIds.length > 0 && this.filterStatusIds.length > 0) {
      // Fetch tasks filtered by category AND selected subcategories
      console.log(this.filterSubcategoryIds)
      this.fetchTasksByCategoryAndSubcategories(this.filterCategoryId, this.filterSubcategoryIds);
    } else {
      // Only category selected, fetch all tasks in that category
      this.fetchTasksByCategory(this.filterCategoryId);}
    } 
  }*/

    onTitleFilterEnter(): void {
      console.log('123')
  this.applyFilters(); 
  this.filterTitle = ''; 
}

  applyFilters(): void {
   const hasCategory = this.filterCategoryId != null;
  const hasStatuses = this.filterStatusIds && this.filterStatusIds.length > 0;
  const hasTitle = this.filterTitle && this.filterTitle.trim() !== '';
  
  const p = this.page();
    const s = this.size();

    if (hasCategory || hasStatuses || hasTitle) {
      // No category selected: fetch all tasks
      this.taskData.getTasksByFilters(p, s, this.filterCategoryId ?? undefined, this.filterSubcategoryIds, this.filterStatusIds, this.filterTitle?.trim())
        .subscribe({
      next: (resp: PageResponse<Task>) => {
        const mapped = (resp.content ?? []).map(c => ({
          ...c,
          createdAt: new Date((c as any).created_at || c.createdAt),
          updatedAt: new Date((c as any).updated_at || c.updatedAt),
          dueDate: new Date((c as any).due_date || c.dueDate),
        }));

        this.tasks.set(mapped);
        this.page.set(resp.number ?? 0);
        this.totalPages.set(resp.totalPages ?? 0);
        this.totalElements.set(resp.totalElements ?? 0);
        this.cd.detectChanges();
      },
      error: err => {
        console.error('Error loading paged tasks:', err);
      }
    });
    }
  }


  // Fetch tasks for a category only
  fetchTasksByCategory(categoryId: number): void {
    this.taskData.getTasksByCategory(categoryId).subscribe(tasks => {
      this.tasks.set(tasks);
    });
  }

  toggleSubcatDropdown() {
    this.subcatDropdownOpen = !this.subcatDropdownOpen;
  }


  // Toggle dropdown open/close
  toggleStatusDropdown() {
    this.statusDropdownOpen = !this.statusDropdownOpen;
  }

  // Example: statuses = ['TODO', 'IN_PROGRESS', 'IN_REVIEW', 'BLOCKED', 'COMPLETED', 'CANCELLED']

  // Check if all statuses are selected
  areAllStatusesSelected(): boolean {
    return this.filterStatusIds.length === this.allStatuses.length;
  }

  // When the “Select All” checkbox toggled
  onSelectAllStatusesToggle(checked: boolean) {
    if (checked) {
      // Select all statuses
      this.filterStatusIds = [...this.allStatuses];
    } else {
      // Deselect all statuses
      this.filterStatusIds = [];
    }
    this.applyFilters(); // Refetch tasks with updated filter
  }

  // When an individual status checkbox toggled
  onStatusToggle(status: string, checked: boolean) {
    if (checked) {
      if (!this.filterStatusIds.includes(status)) {
        this.filterStatusIds.push(status);
      }
    } else {
      this.filterStatusIds = this.filterStatusIds.filter(s => s !== status);
    }
    this.applyFilters();
  }

  sortDirection: 'asc' | 'desc' = 'asc';

toggleSortByDueDate() {
  this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
  this.applyFilters();
}

}
