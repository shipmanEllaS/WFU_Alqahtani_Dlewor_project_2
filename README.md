## Question 9
**Q:** Out of all the Big-Oh running times you have seen so far, what you think is the 
running time for linearSearch()?

**A:** I think the runtime of my linearSearch() method is O(n), because the method contains 
one for-loop. The complexity of one for-loop is O(n), meaning that the complexity of
the loop scales linearly with the size of data (n) submitted as input. Although there is an 
if-statement within the for-loop, its complexity is O(1) because it does not contain an 
else branch. Therefore, the total complexity of linearSearch is O(n) becuase it is of a
higher degree of n compared to O(1) (where 1 = n<sup>0</sup> and n = n<sup>1</sup>).

## Client Feedback
The client testing the software is a native Spanish speaker named Dayannara García 
(garcd24@wfu.edu). She played the game using the Spanish dictionary twice, winning 
and losing one round each. She commented that she enjoyed the game, but that the 
addition of an on-screen list of letters that had been played would improve her 
experience. Because there was no built-in method to track letters used in previous 
guesses, she would forget which words she had yet to try. 

I believe Dayannara's feedback was helpful and would serve as a useful jumping off point
to further improve the game. Perhaps a colorized alphabet could be added to the game, where
a list of letters is updated to highlight gray/yellow/green letters after every turn. 
