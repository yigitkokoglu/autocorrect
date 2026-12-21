/*
Author: Hamza Topalan
 
Our own merge sort. Sorts the given array itself.
Words: needed for binary search. Candidates: needed for the heap vs full sort experiment.
*/
public class MergeSort{

/* mergeArray:
Parameters: words -> the array that we have to sort, temp -> temporary array to help us to sort the array
            low -> start of the left half, mid-> end of the left half, high -> end of the right half
Returns: nothing, words array becomes sorted
Time complexity: O(n) -> n = high - low + 1
*/
    private static void mergeArray(String[] words, String[] temp, int low, int mid, int high){

        int i = low; // index of the left half
        int j = mid + 1; // index of the right half
        int k = low; // index for our temp array

        while(i <= mid && j <= high){ // while both halves still have words
            if(words[j].compareTo(words[i]) < 0){ // if words[j] comes before words[i] alphabetically 
                temp[k] = words[j]; // put words[j] into temp array
                j++; 
            }
            else{ // if words[i] comes first or they are equal
                temp[k] = words[i]; // put words[i] into temp array
                i++;
            }
            k++;
        }

        // now one half is finished, but we don't know which one. so we look into both. The rest is already sorted, so we just copy it
        while(i <= mid){ // if left still has words
            temp[k] = words[i]; 
            i++;
            k++;
        }
        
        while(j <= high){ // if right still has words
            temp[k] = words[j];
            j++;
            k++;
        }

        for(int t = low; t <= high; t++){
            words[t] = temp[t]; // copy the sorted part of temp array into our words array
        }

    }

/* mergeArray:
Same as the string version, but for candidates.
instead of compareTo, we use isBetterThan.
Returns: nothing, candidates becomes sorted from best to worst
Time complexity: O(n) -> n = high - low + 1 
*/
    private static void mergeArray(Candidate[] candidates, Candidate[] temp, int low, int mid, int high){

        int i = low;
        int j = mid + 1;
        int k = low;

        while(i <= mid && j <= high){ // while both halves still have candidates
            if(candidates[j].isBetterThan(candidates[i])){ // if candidates[j] is better than candidates[i]
                temp[k] = candidates[j];
                j++;
            }
            else{
                temp[k] = candidates[i];
                i++;
            }
            k++;
        }

        while(i <= mid){
            temp[k] = candidates[i];
            i++;
            k++;
        }

        while(j <= high){
            temp[k] = candidates[j];
            j++;
            k++;
        }

        for(int t = low; t <= high; t++){
            candidates[t] = temp[t];
        }
    }

/* mergeSort:
Parameters: words and temp, same as the merge methods parameters, 
            low -> first index of the part we sort, high -> last index of the part we sort
Returns: nothing, words array becomes sorted
Time complexity: O(nlogn) -> n = high - low + 1
 */
    private static void mergeSort(String[] words, String[] temp, int low, int high){

        if(low >= high){ // if the part has 0 or 1 words, its already sorted
            return;
        }

        int mid = (low + high) / 2; // middle index
        
        mergeSort(words, temp, low, mid); // sort the left half
        mergeSort(words, temp, mid + 1, high); // sort the right half
        mergeArray(words,temp, low, mid, high); // put the two sorted halves together

    }

/* mergeSort:
Same as the string version, but for candidates
Time complexity: O(nlogn) -> n = high - low + 1 
*/
    private static void mergeSort(Candidate[] candidates, Candidate[] temp, int low, int high){
        
        if(low >= high){ 
            return;
        }

        int mid = (low + high) / 2; 
        
        mergeSort(candidates, temp, low, mid); 
        mergeSort(candidates, temp, mid + 1, high); 
        mergeArray(candidates,temp, low, mid, high);

    }

/* sort:
Parameters: words, same as the other methods parameters,
Returns: nothing, words array becomes sorted
Time complexity: O(nlogn) -> n = words.length
 */
    static void sort(String[] words){
        
        String[] temp = new String[words.length]; // we create one temp array for all of the merges
        mergeSort(words, temp, 0, words.length - 1); // sorting the whole array
    
    }

/* sort:
Parameters: candidates -> the array that we want to sort from best to worst
Returns: nothing, candidates array becomes sorted
Time complexity: O(nlogn) -> n = candidates.length
 */
    static void sort(Candidate[] candidates){

        Candidate[] temp = new Candidate[candidates.length];
        mergeSort(candidates, temp, 0, candidates.length - 1);

    }

}