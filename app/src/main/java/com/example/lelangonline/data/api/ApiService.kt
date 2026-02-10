package com.example.lelangonline.data.api

import com.example.lelangonline.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // --- Auth & Profile ---
    @POST("register.php")
    suspend fun register(@Body request: Map<String, String>): Response<ApiResponse<Masyarakat>>

    @POST("login.php")
    suspend fun login(@Body request: Map<String, String>): Response<ApiResponse<Masyarakat>>

    @POST("admin_login.php")
    suspend fun adminLogin(@Body request: Map<String, String>): Response<ApiResponse<Petugas>>

    @POST("admin_register.php")
    suspend fun adminRegister(@Body request: Map<String, String>): Response<ApiResponse<Petugas>>

    @GET("get_staff.php")
    suspend fun getStaff(): Response<ApiResponse<List<Petugas>>>

    @GET("get_users.php")
    suspend fun getUsers(): Response<ApiResponse<List<Masyarakat>>>

    @POST("update_profile.php")
    suspend fun updateProfile(@Body request: Map<String, String>): Response<ApiResponse<Void>>

    @POST("change_password.php")
    suspend fun changePassword(@Body request: Map<String, String>): Response<ApiResponse<Void>>

    // --- Auctions ---
    @GET("get_auctions.php")
    suspend fun getAuctions(): Response<ApiResponse<List<Lelang>>>

    @GET("get_auction_detail.php")
    suspend fun getAuctionDetail(@Query("id") id: Int): Response<ApiResponse<Barang>>

    @GET("get_auction_bids.php")
    suspend fun getAuctionBids(@Query("id_lelang") idLelang: Int): Response<ApiResponse<List<BidHistoryItem>>>

    @GET("get_winner_auctions.php")
    suspend fun getWinnerAuctions(@Query("id_user") idUser: Int): Response<ApiResponse<List<Lelang>>>

    @POST("open_auction.php")
    suspend fun openAuction(@Body request: Map<String, Int>): Response<ApiResponse<Lelang>>

    @POST("close_auction.php")
    suspend fun closeAuction(@Body request: Map<String, Int>): Response<ApiResponse<Lelang>>

    // --- Bidding ---
    @POST("place_bid.php")
    suspend fun placeBid(@Body request: Map<String, Int>): Response<ApiResponse<HistoryLelang>>

    @GET("get_my_bids.php")
    suspend fun getMyBids(@Query("id_user") idUser: Int): Response<ApiResponse<List<BidHistoryItem>>>

    // --- Production Ready Expansion ---

    // 2. Watchlist
    @GET("get_watchlist.php")
    suspend fun getWatchlist(@Query("id_user") idUser: Int): Response<ApiResponse<List<Lelang>>>

    @POST("toggle_watchlist.php")
    suspend fun toggleWatchlist(@Body request: Map<String, Int>): Response<ApiResponse<Void>>

    // 4. Leaderboard & Gamification
    @GET("get_leaderboard.php")
    suspend fun getLeaderboard(): Response<ApiResponse<List<LeaderboardItem>>>

    // 7. Price Analytics (Chart Data)
    @GET("get_price_history.php")
    suspend fun getPriceHistory(@Query("id_lelang") idLelang: Int): Response<ApiResponse<List<BidHistoryItem>>>

    // --- Management & Analytics ---
    @GET("get_barang.php")
    suspend fun getBarang(): Response<ApiResponse<List<Barang>>>

    @POST("create_item.php")
    suspend fun createItem(@Body request: Map<String, String>): Response<ApiResponse<Barang>>

    @POST("update_item.php")
    suspend fun updateItem(@Query("id") id: Int, @Body request: Map<String, String>): Response<ApiResponse<Barang>>

    @POST("delete_item.php")
    suspend fun deleteItem(@Query("id") id: Int): Response<ApiResponse<Void>>

    @GET("get_staff_activity.php")
    suspend fun getStaffActivity(@Query("id_petugas") idPetugas: Int): Response<ApiResponse<List<Lelang>>>

    @GET("get_notifications.php")
    suspend fun getNotifications(@Query("id_user") idUser: Int): Response<ApiResponse<List<ActivityLog>>>
}
