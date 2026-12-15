export {};

interface Book {
  id: number;
  title: string;
  author: string;
  price: number;
}

type UpdateBook = Partial<Book>;

const book: Book = { id: 1, title: "Clean Code", author: "Robert C. Martin", price: 500 };
const priceUpdate: UpdateBook = { price: 600 };
const updatedBook: Book = { ...book, ...priceUpdate };

console.log("Original Book Price: " + book.price);
console.log("Updated Book Price: " + updatedBook.price);

// A Book also requires id, title and author.
// const invalidBook: Book = { price: 600 };
